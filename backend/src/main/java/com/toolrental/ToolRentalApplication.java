package com.toolrental;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
@Tag(name = "Health", description = "Application Health Checks")
public class ToolRentalApplication {

	public static void main(String[] args) {
		SpringApplication.run(ToolRentalApplication.class, args);
	}

	@GetMapping("/api/health")
	@Operation(summary = "Health check", description = "Check if the application is running and healthy")
	@ApiResponse(responseCode = "200", description = "Application is healthy")
	public String health() {
		return "Tool Rental Service is running!";
	}
}