package com.carrental.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.carrental.dto.BranchUtilisationReport;
import com.carrental.dto.CarUtilisationReport;
import com.carrental.exception.BranchNotFoundException;
import com.carrental.exception.CarNotAvailableException;
import com.carrental.exception.CarNotFoundException;
import com.carrental.exception.CustomerNotFoundException;
import com.carrental.exception.LicenseValidationException;
import com.carrental.exception.RentalNotFoundException;
import com.carrental.model.Branch;
import com.carrental.model.Car;
import com.carrental.model.Customer;
import com.carrental.model.PickupInspectionRequest;
import com.carrental.model.Rental;
import com.carrental.model.RentalReturnRequest;
import com.carrental.repository.BranchRepository;
import com.carrental.repository.CarRepository;
import com.carrental.repository.CustomerRepository;
import com.carrental.repository.MaintenanceRepository;
import com.carrental.repository.RentalRepository;

@Service
public class RentalService {

    private static final Logger log = LoggerFactory.getLogger(RentalService.class);

    public static final double LATE_FEE_MULTIPLIER = 1.5;
    public static final double FUEL_CHARGE_PER_PERCENT = 5.0;

    private final RentalRepository rentalRepository;
    private final CarRepository carRepository;
    private final CustomerRepository customerRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final BranchRepository branchRepository;

    public RentalService(RentalRepository rentalRepository,
                         CarRepository carRepository,
                         CustomerRepository customerRepository,
                         MaintenanceRepository maintenanceRepository,
                         BranchRepository branchRepository) {
        this.rentalRepository = rentalRepository;
        this.carRepository = carRepository;
        this.customerRepository = customerRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.branchRepository = branchRepository;
    }

    private String getLoggedInEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null ? authentication.getName() : "system";
    }

    private boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }

    private boolean isStaffOrAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                                || authority.getAuthority().equals("ROLE_STAFF"));
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("End date must be after start date");
        }
    }

    public void addRental(Rental rental) {
        rentalRepository.save(rental);
    }

    @Transactional
    public Rental rentCar(int customerId, int carId, LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);
        if (startDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Booking start date cannot be in the past");
        }

        Car car = carRepository.findByIdForUpdate(carId)
                .orElseThrow(() -> new CarNotFoundException("Car not found with ID: " + carId));

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + customerId));

        if (!isAdmin() && !customer.getEmail().equalsIgnoreCase(getLoggedInEmail())) {
            throw new AccessDeniedException("You can only create rentals for your own account");
        }

        if (customer.getLicenseNumber() == null || customer.getLicenseNumber().isBlank()) {
            throw new LicenseValidationException("Driving licence number is missing");
        }
        if (customer.getLicenseExpiryDate() == null || customer.getLicenseExpiryDate().isBefore(endDate)) {
            throw new LicenseValidationException(
                    "Driving licence is expired or expires before the rental end date");
        }
        if (!"VERIFIED".equalsIgnoreCase(customer.getLicenseVerificationStatus())) {
            throw new LicenseValidationException(
                    "Driving licence must be verified before booking (current status: "
                            + customer.getLicenseVerificationStatus() + ")");
        }

        if (!car.isAvailable()) {
            throw new CarNotAvailableException("Car with id " + carId + " is currently unavailable");
        }

        if (rentalRepository.checkOverlap(carId, startDate, endDate)) {
            throw new CarNotAvailableException(
                    "Car with id " + carId
                            + " is already rented for the particular date. Try changing the dates to rent it");
        }

        if (maintenanceRepository.checkMaintenanceOverlap(carId, startDate, endDate)) {
            throw new CarNotAvailableException(
                    "Car is scheduled for maintenance during the requested dates.");
        }

        long days = endDate.toEpochDay() - startDate.toEpochDay();
        double baseAmount = round2(days * car.getPricePerDay());

        Rental rental = new Rental(customer, car, startDate, endDate, baseAmount, "ACTIVE");
        Rental saved = rentalRepository.save(rental);
        log.info("Rental created: rentalId={} carId={} days={} baseAmount={}",
                saved.getId(), carId, days, baseAmount);
        return saved;
    }

    public Rental returnCar(int rentalId, double extraCharges,
                            String returnCondition, String inspectionNotes) {
        RentalReturnRequest request = new RentalReturnRequest();
        request.setExtraCharges(extraCharges);
        request.setReturnCondition(returnCondition);
        request.setInspectionNotes(inspectionNotes);
        return returnCar(rentalId, request);
    }

    @Transactional
    public Rental returnCar(int rentalId, RentalReturnRequest request) {
        Rental rental = getRental(rentalId);

        if (!"ACTIVE".equals(rental.getStatus())) {
            throw new IllegalArgumentException("This rental is already returned or not available");
        }

        if (request.getExtraCharges() < 0 || request.getDamageCharge() < 0) {
            throw new IllegalArgumentException("Charges cannot be negative.");
        }

        if (request.getReturnOdometer() != null
                && rental.getPickupOdometer() != null
                && request.getReturnOdometer() < rental.getPickupOdometer()) {
            throw new IllegalArgumentException(
                    "Return odometer cannot be less than pickup odometer");
        }

        if (request.isDamageReported()
                && (request.getDamageDescription() == null || request.getDamageDescription().isBlank())) {
            throw new IllegalArgumentException(
                    "Damage description is required when damage is reported");
        }

        LocalDate actualReturnDate = request.getActualReturnDate() != null
                ? request.getActualReturnDate()
                : LocalDate.now();

        double lateFee = 0.0;
        if (rental.getEndDate() != null && actualReturnDate.isAfter(rental.getEndDate())) {
            long lateDays = actualReturnDate.toEpochDay() - rental.getEndDate().toEpochDay();
            double dailyRate = rental.getCar() != null ? rental.getCar().getPricePerDay() : 0.0;
            lateFee = round2(lateDays * dailyRate * LATE_FEE_MULTIPLIER);
        }

        double fuelCharge = 0.0;
        if (rental.getPickupFuelLevel() != null
                && request.getReturnFuelLevel() != null
                && request.getReturnFuelLevel() < rental.getPickupFuelLevel()) {
            double fuelDrop = rental.getPickupFuelLevel() - request.getReturnFuelLevel();
            fuelCharge = round2(fuelDrop * FUEL_CHARGE_PER_PERCENT);
        }

        double damageCharge = round2(request.getDamageCharge());
        double manualExtra = round2(request.getExtraCharges());
        double totalExtra = round2(lateFee + fuelCharge + damageCharge + manualExtra);

        double base = rental.getBaseAmount() > 0 ? rental.getBaseAmount() : rental.getTotalAmount();
        rental.setBaseAmount(base);
        rental.setLateFee(lateFee);
        rental.setFuelCharge(fuelCharge);
        rental.setDamageCharge(damageCharge);
        rental.setExtraCharges(totalExtra);
        rental.setTotalAmount(round2(base + totalExtra));
        rental.setStatus("RETURNED");

        rental.setActualReturnDate(actualReturnDate);
        rental.setReturnOdometer(request.getReturnOdometer());
        rental.setReturnFuelLevel(request.getReturnFuelLevel());
        rental.setReturnCondition(request.getReturnCondition());
        rental.setInspectionNotes(request.getInspectionNotes());
        rental.setDamageReported(request.isDamageReported());
        rental.setDamageDescription(request.getDamageDescription());
        rental.setReturnInspectedBy(getLoggedInEmail());
        rental.setReturnInspectedAt(LocalDateTime.now());

        Rental saved = rentalRepository.save(rental);
        log.info("Rental returned: rentalId={} lateFee={} fuelCharge={} damageCharge={} extraCharges={} totalAmount={}",
                saved.getId(), lateFee, fuelCharge, damageCharge, totalExtra, saved.getTotalAmount());
        return saved;
    }

    public Rental cancelRental(int rentalId) {
        Rental rental = getRental(rentalId);

        if (!"ACTIVE".equals(rental.getStatus())) {
            throw new IllegalArgumentException("Only active bookings can be cancelled");
        }
        if (rental.getPickupOdometer() != null) {
            throw new IllegalArgumentException("Booking cannot be cancelled after vehicle pickup");
        }

        rental.setStatus("CANCELLED");
        Rental saved = rentalRepository.save(rental);
        log.info("Rental cancelled: rentalId={}", saved.getId());
        return saved;
    }

    public Rental getRental(int rentalId) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new RentalNotFoundException("Rental with id " + rentalId + " not found"));

        if (!isStaffOrAdmin() && (rental.getCustomer() == null
                || rental.getCustomer().getEmail() == null
                || !rental.getCustomer().getEmail().equalsIgnoreCase(getLoggedInEmail()))) {
            throw new AccessDeniedException("You are not authorized to access this rental");
        }

        return rental;
    }

    public List<Rental> getAllRentals() {
        return rentalRepository.findAll();
    }

    public Page<Rental> getAllRentals(Pageable pageable) {
        return rentalRepository.findAll(pageable);
    }

    public List<Rental> getMyRentals() {
        return rentalRepository.findByCustomer_Email(getLoggedInEmail());
    }

    public Page<Rental> getMyRentals(Pageable pageable) {
        return rentalRepository.findByCustomer_Email(getLoggedInEmail(), pageable);
    }

    private long calculateBookedDays(List<Rental> rentals, LocalDate startDate, LocalDate endDate) {
        Set<LocalDate> bookedDates = new HashSet<>();
        for (Rental rental : rentals) {
            LocalDate overlapStart = rental.getStartDate().isAfter(startDate)
                    ? rental.getStartDate()
                    : startDate;
            LocalDate overlapEnd = rental.getEndDate().isBefore(endDate)
                    ? rental.getEndDate()
                    : endDate;
            for (LocalDate date = overlapStart; date.isBefore(overlapEnd); date = date.plusDays(1)) {
                bookedDates.add(date);
            }
        }
        return bookedDates.size();
    }

    public double getUtilisation(int carId, LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);
        if (!carRepository.existsById(carId)) {
            throw new CarNotFoundException("Car not found with ID: " + carId);
        }

        long totalDays = endDate.toEpochDay() - startDate.toEpochDay();
        List<Rental> rentals = rentalRepository.findOverlappingRentals(carId, startDate, endDate);
        long bookedDays = calculateBookedDays(rentals, startDate, endDate);

        return Math.round((double) bookedDays / totalDays * 10000.0) / 100.0;
    }

    public List<CarUtilisationReport> getCarUtilisationReports(LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);
        long totalDays = endDate.toEpochDay() - startDate.toEpochDay();
        List<CarUtilisationReport> reports = new ArrayList<>();

        for (Car car : carRepository.findAll()) {
            List<Rental> rentals = rentalRepository.findOverlappingRentals(car.getId(), startDate, endDate);
            long bookedDays = calculateBookedDays(rentals, startDate, endDate);
            double utilisation = Math.round((double) bookedDays / totalDays * 10000.0) / 100.0;
            double revenue = round2(rentals.stream().mapToDouble(Rental::getTotalAmount).sum());
            Integer branchId = car.getBranch() != null ? car.getBranch().getId() : null;
            String branchName = car.getBranch() != null ? car.getBranch().getName() : null;

            reports.add(new CarUtilisationReport(
                    car.getId(),
                    car.getBrand(),
                    car.getModel(),
                    branchId,
                    branchName,
                    totalDays,
                    bookedDays,
                    utilisation,
                    rentals.size(),
                    revenue));
        }
        return reports;
    }

    public BranchUtilisationReport getBranchUtilisationReport(int branchId, LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new BranchNotFoundException("Branch not found with id: " + branchId));
        return buildBranchUtilisationReport(branch, startDate, endDate);
    }

    public List<BranchUtilisationReport> getBranchUtilisationReports(LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);
        List<BranchUtilisationReport> reports = new ArrayList<>();
        for (Branch branch : branchRepository.findAll()) {
            reports.add(buildBranchUtilisationReport(branch, startDate, endDate));
        }
        return reports;
    }

    private BranchUtilisationReport buildBranchUtilisationReport(Branch branch, LocalDate startDate, LocalDate endDate) {
        long totalDays = endDate.toEpochDay() - startDate.toEpochDay();
        List<Car> branchCars = carRepository.findByBranchId(branch.getId());
        int totalCars = branchCars.size();
        long totalAvailableCarDays = totalCars * totalDays;

        long totalBookedDays = 0;
        int activeCount = 0;
        int completedCount = 0;
        double totalRevenue = 0.0;
        double totalExtraCharges = 0.0;

        for (Car car : branchCars) {
            List<Rental> rentals = rentalRepository.findOverlappingRentals(car.getId(), startDate, endDate);
            totalBookedDays += calculateBookedDays(rentals, startDate, endDate);
            for (Rental rental : rentals) {
                if ("ACTIVE".equals(rental.getStatus())) {
                    activeCount++;
                } else if ("RETURNED".equals(rental.getStatus())) {
                    completedCount++;
                }
                totalRevenue += rental.getTotalAmount();
                totalExtraCharges += rental.getExtraCharges();
            }
        }

        double avgUtilisation = totalAvailableCarDays > 0
                ? Math.round((double) totalBookedDays / totalAvailableCarDays * 10000.0) / 100.0
                : 0.0;

        return new BranchUtilisationReport(
                branch.getId(),
                branch.getName(),
                branch.getCity(),
                totalCars,
                activeCount,
                completedCount,
                totalBookedDays,
                totalAvailableCarDays,
                avgUtilisation,
                round2(totalRevenue),
                round2(totalExtraCharges));
    }

    public Rental recordPickupInspection(int rentalId, PickupInspectionRequest request) {
        Rental rental = getRental(rentalId);

        if (!"ACTIVE".equals(rental.getStatus())) {
            throw new IllegalArgumentException("Pickup Inspection available only for active rentals");
        }

        if (rental.getPickupOdometer() != null) {
            throw new IllegalArgumentException("Pickup inspection is already recorded.");
        }

        rental.setPickupFuelLevel(request.getPickupFuelLevel());
        rental.setPickupOdometer(request.getPickupOdometer());
        rental.setPickupNotes(request.getPickupNotes());
        rental.setPickupInspectedBy(getLoggedInEmail());
        rental.setPickupInspectedAt(LocalDateTime.now());

        Rental saved = rentalRepository.save(rental);
        log.info("Pickup inspection recorded: rentalId={} odometer={} fuelLevel={}",
                saved.getId(), saved.getPickupOdometer(), saved.getPickupFuelLevel());
        return saved;
    }

    public void deleteRental(int rentalId) {
        if (rentalRepository.existsById(rentalId)) {
            rentalRepository.deleteById(rentalId);
        } else {
            throw new RentalNotFoundException("Rental not found to delete");
        }
    }
}
