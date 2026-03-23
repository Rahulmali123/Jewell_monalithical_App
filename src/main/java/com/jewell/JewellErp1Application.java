package com.jewell;

import org.modelmapper.ModelMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class JewellErp1Application {

	public static void main(String[] args) {
		SpringApplication.run(JewellErp1Application.class, args);
	}

	@Bean
	ModelMapper modelMapper() {
		return new ModelMapper();
	}

//	Roles: APP_OWNER, SHOP_OWNER, KARIGAR
//
//	Users:
//
//	App Owner → full access
//
//	Shop Owner → manages products, inventory, invoices
//
//	Karigar → manages Karigar Services

//		{
//		  "name": "Shop Owner 1",
//		  "email": "shop1@example.com",
//		  "password": "shop123",
//		  "roles": ["SHOP_OWNER"]
//		}

//		{
//		  "name": "Admin Owner",
//		  "email": "appowner@example.com",
//		  "password": "admin123",
//		  "roles": ["APP_OWNER"]
//		}
//	
//		{
//	  "name": "Karigar User",
//	  "email": "karigar@example.com",
//	  "password": "karigar123",
//	  "roles": ["KARIGAR"]
//	}

}
