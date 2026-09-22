package com.ambika.invoiceSaas.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

	@GetMapping("/login")
	public String login() {
		return "auth/login";
	}

	@GetMapping("/signup")
	public String signup() {
		return "auth/signup";
	}

	@GetMapping("/dashboard")
	public String dashboard() {
		return "dashboard/dashboard";
	}

	@GetMapping("/customers")
	public String customers() {
		return "customer/customers";
	}

	@GetMapping("/customers/add")
	public String addCustomer() {
		return "customer/add-customer";
	}
	
	@GetMapping("/products")
	public String products() {
		return "products/products";
	}
	
	@GetMapping("/products/add")
	public String addProducts() {
		return "products/add-product";
	}
	
	@GetMapping("/invoice")
	public String invoice() {
		return "invoice/invoice";
	}
	
	@GetMapping("/company")
	public String noCompany() {
		return "company/no_company";
	}
	
	@GetMapping("/add_company")
	public String addCompany() {
		return "company/add_company";
	}

}
