package com.carrental.controller;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.carrental.dto.LicenseVerificationRequest;
import com.carrental.model.Customer;
import com.carrental.service.CustomerService;
import com.carrental.util.PaginationUtils;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

@RestController
public class CustomerController {
	private CustomerService customerService;
	public CustomerController(CustomerService customerService) {
		this.customerService=customerService;
	}
	
	@PostMapping("/api/customers")
	@Operation(summary="Add a customer")
	public ResponseEntity<Customer> addCustomer(@Valid @RequestBody Customer customer) {
		Customer savedCustomer=customerService.addCustomer(customer);
		return ResponseEntity.status(HttpStatus.CREATED).body(savedCustomer);
		
	}
	
	@GetMapping("/api/customers")
	@Operation(summary = "Get all customers")
	public List<Customer> getCustomers() {
		return customerService.getCustomers();
		}

	@GetMapping("/api/customers/paged")
	@Operation(summary = "Get paginated customers")
	public ResponseEntity<Page<Customer>> getCustomersPaged(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "id") String sortBy,
			@RequestParam(defaultValue = "asc") String direction) {
		return ResponseEntity.ok(customerService.getCustomers(
				PaginationUtils.createPageable(
						page, size, sortBy, direction,
						Set.of("id", "name", "email", "licenseExpiryDate", "licenseVerificationStatus"))));
	}
	
	@GetMapping("/api/customers/{id}")
	public ResponseEntity<Customer> getCustomer(@PathVariable int id){
		Customer responseCustomer=customerService.getCustomer(id);
		return ResponseEntity.ok(responseCustomer);
	}
	
	@DeleteMapping("/api/customers/{id}")
	public ResponseEntity<Void> deleteCustomer(@PathVariable int id){
		customerService.deleteCustomer(id);
		return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
	}
	@GetMapping("/api/customers/me")
	@Operation(summary = "Get my customer profile")
	public ResponseEntity<Customer> getMyProfile() {
	    Customer customer = customerService.getMyProfile();
	    return ResponseEntity.ok(customer);
	}

	@PutMapping("/api/customers/me")
	@Operation(summary = "Update my customer profile")
	public ResponseEntity<Customer> updateMyProfile(
	        @Valid @RequestBody Customer customer) {
	    Customer updatedCustomer =
	            customerService.updateMyProfile(customer);
	    return ResponseEntity.ok(updatedCustomer);
	}

	@PostMapping("/api/customers/me/license")
	@Operation(summary = "Upload driving licence document for my profile")
	public ResponseEntity<Customer> uploadMyLicense(
	        @RequestParam("file") MultipartFile file) {
	    return ResponseEntity.ok(customerService.uploadMyLicense(file));
	}

	@PostMapping("/api/customers/{id}/license")
	@Operation(summary = "Upload driving licence document for a customer")
	public ResponseEntity<Customer> uploadCustomerLicense(
	        @PathVariable int id,
	        @RequestParam("file") MultipartFile file) {
	    return ResponseEntity.ok(customerService.uploadLicenseForCustomer(id, file));
	}

	@PutMapping("/api/customers/{id}/verify-license")
	@Operation(summary = "Verify or reject a customer's driving licence")
	public ResponseEntity<Customer> verifyCustomerLicense(
	        @PathVariable int id,
	        @Valid @RequestBody LicenseVerificationRequest request) {
	    return ResponseEntity.ok(customerService.verifyCustomerLicense(id, request));
	}
	
}
