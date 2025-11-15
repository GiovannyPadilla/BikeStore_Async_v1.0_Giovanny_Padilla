package workers;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;
import messaging.Queues;
import model.OrderMessage;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class PaymentWorker {
    private final ObjectMapper om;
    private final JmsTemplate jms;
    public PaymentWorker(ObjectMapper om, JmsTemplate jms){ this.om=om; this.jms=jms; }

    @JmsListener(destination = Queues.ORDERS_Q, concurrency = "1")
    public void handle(Message message) throws Exception {
        if (!(message instanceof TextMessage text)) return;
        var payload = om.readValue(text.getText(), model.OrderMessage.class);
        var orderId = payload.getOrderId();

        int retry = message.propertyExists(Queues.RETRY_PROP) ? message.getIntProperty(Queues.RETRY_PROP) : 0;
        boolean ok = java.util.concurrent.ThreadLocalRandom.current().nextBoolean(); // 50%

        if (!ok) {
            if (retry < 3) {
                int next = retry + 1;
                // re-publica con el mismo JSON (status PENDING) y xRetry+1
                jms.send(Queues.ORDERS_Q, sess -> {
                    var t = sess.createTextMessage(text.getText());
                    t.setIntProperty(Queues.RETRY_PROP, next);
                    return t;
                });
                System.out.printf("[%s][%s] PaymentWorker RETRY=%d orderId=%s%n",
                        java.time.Instant.now(), Thread.currentThread().getName(), next, orderId);
            } else {
                // marca FAILED y manda a DLQ
                payload.setPaymentStatus("FAILED");
                var failedJson = om.writeValueAsString(payload);
                jms.convertAndSend(Queues.DLQ, failedJson);
                System.out.printf("[%s][%s] PaymentWorker FAILED->DLQ orderId=%s%n",
                        java.time.Instant.now(), Thread.currentThread().getName(), orderId);
            }
            return; // listener auto-ack
        }

        // pago OK: marca PAID y publica a la cola de pagados
        payload.setPaymentStatus("PAID");
        var paidJson = om.writeValueAsString(payload);
        jms.convertAndSend(Queues.ORDERS_PAID_Q, paidJson);
        System.out.printf("[%s][%s] PaymentWorker PAID orderId=%s%n",
                java.time.Instant.now(), Thread.currentThread().getName(), orderId);
    }
}
