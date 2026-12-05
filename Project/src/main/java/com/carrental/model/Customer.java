package com.carrental.model;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
public class Customer {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	
	@NotBlank(message="Name field should not be empty")
	private String name;
	@Email(message="Email format should be followed")
	@NotBlank(message="Email field is mandatory to be filled")
	private String email;
	@NotBlank(message="phone should not be empty")
	private String phone;
	@NotBlank(message = "Driving licence number is mandatory")
	@Column(unique = true)
private String licenseNumber;

	@NotNull(message = "Driving licence expiry date is mandatory")
	private LocalDate licenseExpiryDate;

	private String licenseVerificationStatus = "PENDING";
	private String licenseDocumentPath;
	private String licenseVerificationNotes;
	private LocalDateTime licenseVerifiedAt;
	private String licenseVerifiedBy;

	public Customer() {
	}
	public Customer(int id, String name, String email, String phone) {
		super();
		this.id = id;
		this.name = name;
		this.email = email;
		this.phone = phone;
	}
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getPhone() {
		return phone;
	}
	public void setPhone(String phone) {
		this.phone = phone;
	}
	
	public String getLicenseNumber() {
		return licenseNumber;
	}
	public void setLicenseNumber(String licenseNumber) {
		this.licenseNumber = licenseNumber;
	}
	public LocalDate getLicenseExpiryDate() {
		return licenseExpiryDate;
	}
	public void setLicenseExpiryDate(LocalDate licenseExpiryDate) {
		this.licenseExpiryDate = licenseExpiryDate;
	}
	public String getLicenseVerificationStatus() {
		return licenseVerificationStatus;
	}
	public void setLicenseVerificationStatus(String licenseVerificationStatus) {
		this.licenseVerificationStatus = licenseVerificationStatus;
	}
	public String getLicenseDocumentPath() {
		return licenseDocumentPath;
	}
	public void setLicenseDocumentPath(String licenseDocumentPath) {
		this.licenseDocumentPath = licenseDocumentPath;
	}
	public String getLicenseVerificationNotes() {
		return licenseVerificationNotes;
	}
	public void setLicenseVerificationNotes(String licenseVerificationNotes) {
		this.licenseVerificationNotes = licenseVerificationNotes;
	}
	public LocalDateTime getLicenseVerifiedAt() {
		return licenseVerifiedAt;
	}
	public void setLicenseVerifiedAt(LocalDateTime licenseVerifiedAt) {
		this.licenseVerifiedAt = licenseVerifiedAt;
	}
	public String getLicenseVerifiedBy() {
		return licenseVerifiedBy;
	}
	public void setLicenseVerifiedBy(String licenseVerifiedBy) {
		this.licenseVerifiedBy = licenseVerifiedBy;
	}
	@Override
	public String toString() {
		return "Customer [id=" + id + ", name=" + name + ", email=" + email + ", phone=" + phone + "]";
	}
	
	
}
