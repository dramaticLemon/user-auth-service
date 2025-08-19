package com.join.tab.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/app")
@RestController
public class PointController {
	
	@GetMapping("/page-1")
	public String onlyAdminPage() {
		return null;
	}
	
	@GetMapping("/page-2")
	public String userPage() {
		return null;
	}
}
