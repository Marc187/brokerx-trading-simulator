package com.brokerx.brokerx.adapters.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LandingController {

	@GetMapping("/")
	public String landingPage() {
		// looks for src/main/resources/templates/landing.html
		return "landing";
	}
}
