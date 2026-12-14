package com.alejandro.reservas;

import com.ossiel.commons.clients.HabitacionClient;
import com.ossiel.commons.clients.HuespedClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(clients = {
		HuespedClient.class,
		HabitacionClient.class
})
public class ReservasApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReservasApplication.class, args);
	}

}
