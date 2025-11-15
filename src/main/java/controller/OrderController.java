package controller;


import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import messaging.Queues;
import model.OrderMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/orders")
public class OrderController {
    @Autowired
    private ObjectMapper om;

    @Autowired
    private JmsTemplate jms;
    @PostMapping
    public ResponseEntity<OrderMessage> create(@Valid @RequestBody OrderMessage req) throws Exception {
        var msg = OrderMessage.now(req.getOrderId(), req.getEmail(), req.getTotal()); // paymentStatus=PENDING
        var json = om.writeValueAsString(msg);
        jms.send(Queues.ORDERS_Q, session -> {
            var text = session.createTextMessage(json);
            text.setIntProperty(Queues.RETRY_PROP, 0); // <- "xRetry" o "retry", no "x-retry"
            return text;
        });
        System.out.printf("[%s][%s] PRODUCED orderId=%s%n",
                java.time.Instant.now(), Thread.currentThread().getName(), msg.getOrderId());
        return ResponseEntity.accepted().body(msg);
    }
}
