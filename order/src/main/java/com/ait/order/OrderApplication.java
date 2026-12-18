package com.ait.order;

import com.ait.commons.clients.DriverClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"com.ait.order" , "com.ait.commons"})
@EnableFeignClients(basePackages = "com.ait.commons.clients")
public class OrderApplication {

	public static void main(String[] args) {
		SpringApplication.run(OrderApplication.class, args);
	}

}
