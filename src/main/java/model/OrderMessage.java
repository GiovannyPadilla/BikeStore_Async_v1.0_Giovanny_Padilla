// model/OrderMessage.java
package model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.time.Instant;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderMessage {
    @NotBlank private String orderId;
    @Email @NotBlank private String email;
    @Min(0) private double total;
    private String ts;
    private String paymentStatus;

    public static OrderMessage now(String orderId, String email, double total){
        return OrderMessage.builder()
                .orderId(orderId)
                .email(email)
                .total(total)
                .ts(Instant.now().toString())
                .paymentStatus("PENDING")
                .build();
    }
}
