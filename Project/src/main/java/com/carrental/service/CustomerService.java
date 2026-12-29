package com.carrental.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.carrental.dto.LicenseVerificationRequest;
import com.carrental.exception.CustomerNotFoundException;
import com.carrental.exception.LicenseValidationException;
import com.carrental.model.Customer;
import com.carrental.repository.CustomerRepository;
import com.carrental.repository.RentalRepository;

@Service
public class CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".pdf");

    private final CustomerRepository customerRepository;
    private final RentalRepository rentalRepository;
    private final Path licenseUploadDir;

    public CustomerService(
            CustomerRepository customerRepository,
            RentalRepository rentalRepository,
            @Value("${app.license.upload-dir:uploads/licenses}") String uploadDir) {
        this.customerRepository = customerRepository;
        this.rentalRepository = rentalRepository;
        this.licenseUploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    private String getLoggedInEmail() {
        return SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();
    }

    public Customer addCustomer(Customer customer) {
        if (customerRepository.existsByLicenseNumber(customer.getLicenseNumber())) {
            log.warn("Customer creation rejected: duplicate licence number");
            throw new IllegalArgumentException(
                    "Duplicate license number found!! Kindly verify it.");
        }
        if (customer.getLicenseVerificationStatus() == null || customer.getLicenseVerificationStatus().isBlank()) {
            customer.setLicenseVerificationStatus("PENDING");
        }

        Customer saved = customerRepository.save(customer);
        log.info("Customer created: customerId={} licenseStatus={}",
                saved.getId(), saved.getLicenseVerificationStatus());
        return saved;
    }

    public List<Customer> getCustomers() {
        return customerRepository.findAll();
    }

    public Page<Customer> getCustomers(Pageable pageable) {
        return customerRepository.findAll(pageable);
    }

    public Customer getCustomer(int customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> {
                    log.warn("Customer with ID {} not found", customerId);
                    return new CustomerNotFoundException("Customer with " + customerId + " not found");
                });
    }

    public Customer getMyProfile() {
        return customerRepository.findByEmail(getLoggedInEmail())
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer profile not found for this account"));
    }

    public Customer updateMyProfile(Customer updatedCustomer) {
        String email = getLoggedInEmail();
        Customer customer = customerRepository.findByEmail(email).orElse(null);

        if (customer == null) {
            if (customerRepository.existsByLicenseNumber(updatedCustomer.getLicenseNumber())) {
                throw new IllegalArgumentException(
                        "Duplicate license number found!! Kindly verify it.");
            }
            Customer newCustomer = new Customer();
            newCustomer.setEmail(email);
            newCustomer.setName(updatedCustomer.getName());
            newCustomer.setPhone(updatedCustomer.getPhone());
            newCustomer.setLicenseNumber(updatedCustomer.getLicenseNumber());
            newCustomer.setLicenseExpiryDate(updatedCustomer.getLicenseExpiryDate());
            newCustomer.setLicenseVerificationStatus("PENDING");
            return customerRepository.save(newCustomer);
        }

        boolean licenseChanged =
                !customer.getLicenseNumber().equals(updatedCustomer.getLicenseNumber())
                || (customer.getLicenseExpiryDate() == null
                    ? updatedCustomer.getLicenseExpiryDate() != null
                    : !customer.getLicenseExpiryDate().equals(updatedCustomer.getLicenseExpiryDate()));

        if (!customer.getLicenseNumber().equals(updatedCustomer.getLicenseNumber())
                && customerRepository.existsByLicenseNumber(updatedCustomer.getLicenseNumber())) {
            throw new IllegalArgumentException(
                    "Duplicate license number found!! Kindly verify it.");
        }

        customer.setName(updatedCustomer.getName());
        customer.setPhone(updatedCustomer.getPhone());
        customer.setLicenseNumber(updatedCustomer.getLicenseNumber());
        customer.setLicenseExpiryDate(updatedCustomer.getLicenseExpiryDate());

        if (licenseChanged) {
            customer.setLicenseVerificationStatus("PENDING");
            customer.setLicenseVerifiedAt(null);
            customer.setLicenseVerifiedBy(null);
            customer.setLicenseVerificationNotes(null);
        }

        Customer saved = customerRepository.save(customer);
        log.info("Customer profile updated: customerId={} licenseStatus={}",
                saved.getId(), saved.getLicenseVerificationStatus());
        return saved;
    }

    public Customer uploadMyLicense(MultipartFile file) {
        return storeLicenseDocument(getMyProfile(), file);
    }

    public Customer uploadLicenseForCustomer(int customerId, MultipartFile file) {
        return storeLicenseDocument(getCustomer(customerId), file);
    }

    private Customer storeLicenseDocument(Customer customer, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new LicenseValidationException("License document file must not be empty");
        }

        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "";
        int dotIndex = originalName.lastIndexOf('.');
        String extension = dotIndex >= 0 ? originalName.substring(dotIndex).toLowerCase() : "";
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new LicenseValidationException(
                    "Unsupported license file format. Allowed formats: jpg, jpeg, png, pdf");
        }

        try {
            Files.createDirectories(licenseUploadDir);
            String storedFilename = "customer-" + customer.getId() + "-" + UUID.randomUUID() + extension;
            Path targetPath = licenseUploadDir.resolve(storedFilename).normalize();
            if (!targetPath.startsWith(licenseUploadDir)) {
                throw new LicenseValidationException("Invalid license file path");
            }
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            customer.setLicenseDocumentPath(targetPath.toString());
            customer.setLicenseVerificationStatus("PENDING");
            customer.setLicenseVerifiedAt(null);
            customer.setLicenseVerifiedBy(null);
            customer.setLicenseVerificationNotes(null);

            Customer saved = customerRepository.save(customer);
            log.info("Licence document uploaded: customerId={} extension={} sizeBytes={}",
                    saved.getId(), extension, file.getSize());
            return saved;
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store license document", ex);
        }
    }

    public Customer verifyCustomerLicense(int customerId, LicenseVerificationRequest request) {
        Customer customer = getCustomer(customerId);
        String normalizedStatus = request.getStatus().trim().toUpperCase();

        if (!"VERIFIED".equals(normalizedStatus) && !"REJECTED".equals(normalizedStatus)) {
            throw new LicenseValidationException(
                    "Invalid verification status. Must be VERIFIED or REJECTED");
        }

        if ("VERIFIED".equals(normalizedStatus)) {
            if (customer.getLicenseNumber() == null || customer.getLicenseNumber().isBlank()) {
                throw new LicenseValidationException("Cannot verify license: license number is missing");
            }
            if (customer.getLicenseExpiryDate() == null
                    || customer.getLicenseExpiryDate().isBefore(LocalDate.now())) {
                throw new LicenseValidationException("Cannot verify license: driving license is missing or expired");
            }
        }

        customer.setLicenseVerificationStatus(normalizedStatus);
        customer.setLicenseVerificationNotes(request.getNotes());
        customer.setLicenseVerifiedBy(getLoggedInEmail());
        customer.setLicenseVerifiedAt(LocalDateTime.now());

        Customer saved = customerRepository.save(customer);
        log.info("Licence verification updated: customerId={} status={}", saved.getId(), normalizedStatus);
        return saved;
    }

    public void deleteCustomer(int id) {
        if (customerRepository.existsById(id)) {
            if (rentalRepository.existsByCustomerId(id)) {
                throw new IllegalArgumentException(
                        "Customer associated with rental and can't be deleted");
            } else {
                customerRepository.deleteById(id);
            }
        } else {
            throw new CustomerNotFoundException(
                    "Customer with id " + id + " not found");
        }
    }
}
