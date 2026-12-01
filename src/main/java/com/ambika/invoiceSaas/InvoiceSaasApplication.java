package com.ambika.invoiceSaas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class InvoiceSaasApplication {

	public static void main(String[] args) {
		SpringApplication.run(InvoiceSaasApplication.class, args);
	}

}
