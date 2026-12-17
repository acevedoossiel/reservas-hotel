package com.alejandro.huespedes;


import com.ossiel.commons.clients.ReservaClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"com.alejandro.huespedes", "com.alejandro.commons"})
@EnableFeignClients(clients = ReservaClient.class)
public class HuespedesApplication {

	public static void main(String[] args) {
		SpringApplication.run(HuespedesApplication.class, args);
	}
}