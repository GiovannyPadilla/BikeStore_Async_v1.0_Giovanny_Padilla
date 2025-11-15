package workers;


import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;
import messaging.Queues;
import model.OrderMessage;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class EmailWorker {
    private final ObjectMapper om;
    public EmailWorker(ObjectMapper om){ this.om = om; }

    @JmsListener(destination = Queues.ORDERS_PAID_Q, concurrency = "1")
    public void handle(Message message) throws Exception {
        if (!(message instanceof TextMessage text)) return;
        var msg = om.readValue(text.getText(), model.OrderMessage.class);
        if (!"PAID".equalsIgnoreCase(msg.getPaymentStatus())) return; // defensa

        System.out.printf("[%s][%s] EmailWorker SENT email=%s orderId=%s%n",
                java.time.Instant.now(), Thread.currentThread().getName(), msg.getEmail(), msg.getOrderId());
    }
}
