package com.example.BikeStore_Async_v1.__Giovanny_Padilla;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jms.annotation.EnableJms;

@EnableJms
@SpringBootApplication(scanBasePackages = {
		"controller", "workers", "messaging", "model",
		"com.example.BikeStore_Async_v1.__Giovanny_Padilla"
})
public class Application {
	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}
}
