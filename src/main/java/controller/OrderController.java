package controller;


import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import messaging.Queues;
import model.OrderMessage;
import org.springframework.http.ResponseEntity;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final JmsTemplate jms;
    private final ObjectMapper om;

    public OrderController(JmsTemplate jms, ObjectMapper om) {
        this.jms = jms; this.om = om;
    }

    @PostMapping
    public ResponseEntity<OrderMessage> create(@Valid @RequestBody OrderMessage req) throws Exception {
        var msg = OrderMessage.now(req.getOrderId(), req.getEmail(), req.getTotal());
        var json = om.writeValueAsString(msg);
        jms.send(Queues.ORDERS_Q, session -> {
            var text = session.createTextMessage(json);
            text.setIntProperty(Queues.RETRY_HEADER, 0);
            return text;
        });
        System.out.printf("[%s][%s] PRODUCED orderId=%s%n",
                Instant.now(), Thread.currentThread().getName(), msg.getOrderId());
        return ResponseEntity.accepted().body(msg);
    }
}
