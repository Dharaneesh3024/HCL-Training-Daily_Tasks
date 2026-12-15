package com.carrental;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.multipart.MultipartFile;

import com.carrental.dto.BranchUtilisationReport;
import com.carrental.dto.CarUtilisationReport;
import com.carrental.dto.LicenseVerificationRequest;
import com.carrental.dto.MaintenanceRequest;
import com.carrental.exception.BranchNotFoundException;
import com.carrental.exception.CarNotAvailableException;
import com.carrental.exception.LicenseValidationException;
import com.carrental.model.Branch;
import com.carrental.model.Car;
import com.carrental.model.Customer;
import com.carrental.model.Maintenance;
import com.carrental.model.PickupInspectionRequest;
import com.carrental.model.Rental;
import com.carrental.model.RentalReturnRequest;
import com.carrental.repository.BranchRepository;
import com.carrental.repository.CarRepository;
import com.carrental.repository.CustomerRepository;
import com.carrental.repository.MaintenanceRepository;
import com.carrental.repository.RentalRepository;
import com.carrental.service.BranchService;
import com.carrental.service.CarService;
import com.carrental.service.CustomerService;
import com.carrental.service.MaintenanceService;
import com.carrental.service.RentalService;
import com.carrental.util.PaginationUtils;

public class CarRentalVerificationTest {

    private static final Map<Integer, Branch> branches = new HashMap<>();
    private static final Map<Integer, Car> cars = new HashMap<>();
    private static final Map<Integer, Customer> customers = new HashMap<>();
    private static final Map<Integer, Rental> rentals = new HashMap<>();
    private static final Map<Integer, Maintenance> maintenances = new HashMap<>();

    private static int branchSeq = 1;
    private static int carSeq = 1;
    private static int customerSeq = 1;
    private static int rentalSeq = 1;
    private static int maintenanceSeq = 1;

    private static void setAuth(String email, String role) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        email,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role))));
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Assertion failed: " + message);
        }
    }

    private static void assertEquals(double expected, double actual, String message) {
        if (Math.abs(expected - actual) > 0.01) {
            throw new AssertionError(message + " - expected: " + expected + ", actual: " + actual);
        }
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable ex) {
            if (expectedType.isInstance(ex)) {
                return;
            }
            throw new AssertionError(message + " - expected " + expectedType.getSimpleName()
                    + " but got " + ex.getClass().getSimpleName() + ": " + ex.getMessage(), ex);
        }
        throw new AssertionError(message + " - expected " + expectedType.getSimpleName() + " but nothing was thrown");
    }

    private static boolean datesOverlap(LocalDate s1, LocalDate e1, LocalDate s2, LocalDate e2) {
        return s1.isBefore(e2) && e1.isAfter(s2);
    }

    public static void main(String[] args) throws Exception {
        BranchRepository branchRepo = (BranchRepository) Proxy.newProxyInstance(
                BranchRepository.class.getClassLoader(),
                new Class<?>[]{BranchRepository.class},
                (proxy, method, mArgs) -> switch (method.getName()) {
                    case "save" -> {
                        Branch b = (Branch) mArgs[0];
                        if (b.getId() == 0) {
                            b.setId(branchSeq++);
                        }
                        branches.put(b.getId(), b);
                        yield b;
                    }
                    case "findById" -> Optional.ofNullable(branches.get((Integer) mArgs[0]));
                    case "existsById" -> branches.containsKey((Integer) mArgs[0]);
                    case "findAll" -> new ArrayList<>(branches.values());
                    case "delete" -> {
                        branches.remove(((Branch) mArgs[0]).getId());
                        yield null;
                    }
                    default -> throw new UnsupportedOperationException(method.getName());
                });

        CarRepository carRepo = (CarRepository) Proxy.newProxyInstance(
                CarRepository.class.getClassLoader(),
                new Class<?>[]{CarRepository.class},
                (proxy, method, mArgs) -> switch (method.getName()) {
                    case "save" -> {
                        Car c = (Car) mArgs[0];
                        if (c.getId() == 0) {
                            c.setId(carSeq++);
                        }
                        cars.put(c.getId(), c);
                        yield c;
                    }
                    case "findById", "findByIdForUpdate" -> Optional.ofNullable(cars.get((Integer) mArgs[0]));
                    case "existsById" -> cars.containsKey((Integer) mArgs[0]);
                    case "findAll" -> {
                        if (mArgs != null && mArgs.length == 1 && mArgs[0] instanceof Pageable pageable) {
                            List<Car> all = new ArrayList<>(cars.values());
                            int start = (int) Math.min(pageable.getOffset(), all.size());
                            int end = Math.min(start + pageable.getPageSize(), all.size());
                            yield new PageImpl<>(all.subList(start, end), pageable, all.size());
                        }
                        yield new ArrayList<>(cars.values());
                    }
                    case "findByBranchId" -> {
                        int bid = (Integer) mArgs[0];
                        yield cars.values().stream()
                                .filter(c -> c.getBranch() != null && c.getBranch().getId() == bid)
                                .toList();
                    }
                    case "findByBranchIdAndAvailableTrue" -> {
                        int bid = (Integer) mArgs[0];
                        yield cars.values().stream()
                                .filter(c -> c.isAvailable() && c.getBranch() != null && c.getBranch().getId() == bid)
                                .toList();
                    }
                    case "existsByBranchId" -> {
                        int bid = (Integer) mArgs[0];
                        yield cars.values().stream()
                                .anyMatch(c -> c.getBranch() != null && c.getBranch().getId() == bid);
                    }
                    case "deleteById" -> {
                        cars.remove((Integer) mArgs[0]);
                        yield null;
                    }
                    default -> throw new UnsupportedOperationException(method.getName());
                });

        CustomerRepository customerRepo = (CustomerRepository) Proxy.newProxyInstance(
                CustomerRepository.class.getClassLoader(),
                new Class<?>[]{CustomerRepository.class},
                (proxy, method, mArgs) -> switch (method.getName()) {
                    case "save" -> {
                        Customer c = (Customer) mArgs[0];
                        if (c.getId() == 0) {
                            c.setId(customerSeq++);
                        }
                        customers.put(c.getId(), c);
                        yield c;
                    }
                    case "findById" -> Optional.ofNullable(customers.get((Integer) mArgs[0]));
                    case "findByEmail" -> {
                        String email = (String) mArgs[0];
                        yield customers.values().stream()
                                .filter(c -> email.equalsIgnoreCase(c.getEmail()))
                                .findFirst();
                    }
                    case "existsByLicenseNumber" -> {
                        String lic = (String) mArgs[0];
                        yield customers.values().stream().anyMatch(c -> lic.equals(c.getLicenseNumber()));
                    }
                    case "findAll" -> new ArrayList<>(customers.values());
                    default -> throw new UnsupportedOperationException(method.getName());
                });

        RentalRepository rentalRepo = (RentalRepository) Proxy.newProxyInstance(
                RentalRepository.class.getClassLoader(),
                new Class<?>[]{RentalRepository.class},
                (proxy, method, mArgs) -> switch (method.getName()) {
                    case "save" -> {
                        Rental r = (Rental) mArgs[0];
                        if (r.getId() == 0) {
                            r.setId(rentalSeq++);
                        }
                        rentals.put(r.getId(), r);
                        yield r;
                    }
                    case "findById" -> Optional.ofNullable(rentals.get((Integer) mArgs[0]));
                    case "findAll" -> new ArrayList<>(rentals.values());
                    case "existsByCarId" -> {
                        int cid = (Integer) mArgs[0];
                        yield rentals.values().stream().anyMatch(r -> r.getCar().getId() == cid);
                    }
                    case "checkOverlap" -> {
                        int cid = (Integer) mArgs[0];
                        LocalDate s = (LocalDate) mArgs[1];
                        LocalDate e = (LocalDate) mArgs[2];
                        yield rentals.values().stream()
                                .anyMatch(r -> r.getCar().getId() == cid
                                        && "ACTIVE".equals(r.getStatus())
                                        && datesOverlap(r.getStartDate(), r.getEndDate(), s, e));
                    }
                    case "findOverlappingRentals" -> {
                        int cid = (Integer) mArgs[0];
                        LocalDate s = (LocalDate) mArgs[1];
                        LocalDate e = (LocalDate) mArgs[2];
                        yield rentals.values().stream()
                                .filter(r -> r.getCar().getId() == cid
                                        && ("ACTIVE".equals(r.getStatus()) || "RETURNED".equals(r.getStatus()))
                                        && datesOverlap(r.getStartDate(), r.getEndDate(), s, e))
                                .toList();
                    }
                    default -> throw new UnsupportedOperationException(method.getName());
                });

        MaintenanceRepository maintRepo = (MaintenanceRepository) Proxy.newProxyInstance(
                MaintenanceRepository.class.getClassLoader(),
                new Class<?>[]{MaintenanceRepository.class},
                (proxy, method, mArgs) -> switch (method.getName()) {
                    case "save" -> {
                        Maintenance m = (Maintenance) mArgs[0];
                        if (m.getId() == 0) {
                            m.setId(maintenanceSeq++);
                        }
                        maintenances.put(m.getId(), m);
                        yield m;
                    }
                    case "findById" -> Optional.ofNullable(maintenances.get((Integer) mArgs[0]));
                    case "checkMaintenanceOverlap" -> {
                        int cid = (Integer) mArgs[0];
                        LocalDate s = (LocalDate) mArgs[1];
                        LocalDate e = (LocalDate) mArgs[2];
                        yield maintenances.values().stream()
                                .anyMatch(m -> m.getCar().getId() == cid
                                        && datesOverlap(m.getStartDate(), m.getEndDate(), s, e));
                    }
                    case "checkMaintenanceOverlapExcludingId" -> {
                        int cid = (Integer) mArgs[0];
                        int mid = (Integer) mArgs[1];
                        LocalDate s = (LocalDate) mArgs[2];
                        LocalDate e = (LocalDate) mArgs[3];
                        yield maintenances.values().stream()
                                .anyMatch(m -> m.getCar().getId() == cid
                                        && m.getId() != mid
                                        && datesOverlap(m.getStartDate(), m.getEndDate(), s, e));
                    }
                    default -> throw new UnsupportedOperationException(method.getName());
                });

        Path tempUploadDir = Files.createTempDirectory("carrental-licenses-test");
        BranchService branchService = new BranchService(branchRepo, carRepo);
        CarService carService = new CarService(carRepo, rentalRepo, maintRepo, branchRepo);
        CustomerService customerService = new CustomerService(customerRepo, rentalRepo, tempUploadDir.toString());
        RentalService rentalService = new RentalService(rentalRepo, carRepo, customerRepo, maintRepo, branchRepo);
        MaintenanceService maintenanceService = new MaintenanceService(carRepo, maintRepo, rentalRepo);

        // FR1: Branch & Car CRUD + Branch association
        setAuth("admin@carrental.com", "ADMIN");
        Branch b1 = branchService.addBranch(new Branch("Downtown", "123 Main St", "Austin", "555-0100"));
        Branch b2 = branchService.addBranch(new Branch("Airport", "999 Airport Rd", "Austin", "555-0200"));

        Car c1 = new Car(1, "Toyota", "Camry", 100.0, true);
        c1.setBranch(b1);
        carService.addCar(c1);

        Car c2 = new Car(2, "Honda", "Civic", 80.0, true);
        carService.addCar(c2);
        carService.assignCarToBranch(2, b2.getId());
        assertTrue(carService.getCar(2).getBranch().getId() == b2.getId(), "Car 2 assigned to branch 2");

        Car updatedC2 = new Car(2, "Honda", "Accord", 90.0, true);
        carService.updateCar(2, updatedC2);
        assertEquals(90.0, carService.getCar(2).getPricePerDay(), "Car 2 updated price");
        assertTrue(carService.getCar(2).getBranch().getId() == b2.getId(), "Car 2 retained branch 2");

        assertThrows(IllegalArgumentException.class, () -> branchService.deleteBranch(b1.getId()),
                "Cannot delete branch with assigned cars");
        assertThrows(BranchNotFoundException.class, () -> branchService.getBranchById(999),
                "Missing branch throws BranchNotFoundException");

        // FR3: Licence upload, verification & booking validation
        Customer cust = new Customer(0, "Alice", "alice@example.com", "555-1234");
        cust.setLicenseNumber("DL-12345");
        cust.setLicenseExpiryDate(LocalDate.now().plusYears(1));
        customerService.addCustomer(cust);
        assertTrue("PENDING".equals(cust.getLicenseVerificationStatus()), "Initial status is PENDING");

        setAuth("alice@example.com", "CUSTOMER");
        byte[] pdfBytes = "dummy-pdf".getBytes();
        MultipartFile validFile = new MultipartFile() {
            @Override public String getName() { return "file"; }
            @Override public String getOriginalFilename() { return "license.pdf"; }
            @Override public String getContentType() { return "application/pdf"; }
            @Override public boolean isEmpty() { return pdfBytes.length == 0; }
            @Override public long getSize() { return pdfBytes.length; }
            @Override public byte[] getBytes() { return pdfBytes; }
            @Override public InputStream getInputStream() { return new ByteArrayInputStream(pdfBytes); }
            @Override public void transferTo(File dest) {}
        };
        customerService.uploadMyLicense(validFile);
        assertTrue(cust.getLicenseDocumentPath() != null, "License document path saved");

        LocalDate s1 = LocalDate.now().plusDays(1);
        LocalDate e1 = LocalDate.now().plusDays(4); // 3 days
        assertThrows(LicenseValidationException.class,
                () -> rentalService.rentCar(cust.getId(), 1, s1, e1),
                "Unverified licence cannot book");

        setAuth("staff@carrental.com", "STAFF");
        LicenseVerificationRequest verifyReq = new LicenseVerificationRequest();
        verifyReq.setStatus("VERIFIED");
        verifyReq.setNotes("Checked physical ID");
        customerService.verifyCustomerLicense(cust.getId(), verifyReq);
        assertTrue("VERIFIED".equals(cust.getLicenseVerificationStatus()), "Customer licence verified");

        // FR2 & FR7: Availability search + Maintenance blocking
        setAuth("admin@carrental.com", "ADMIN");
        maintenanceService.scheduleMaintenance(
                new MaintenanceRequest(2, LocalDate.now().plusDays(1), LocalDate.now().plusDays(3), "Oil change"));

        List<Car> availAll = carService.getAvailableCars(s1, e1, null);
        assertTrue(availAll.size() == 1 && availAll.get(0).getId() == 1,
                "Only car 1 available (car 2 in maintenance)");
        List<Car> availBranch2 = carService.getAvailableCars(s1, e1, b2.getId());
        assertTrue(availBranch2.isEmpty(), "Branch 2 has no available cars during maintenance");
        assertThrows(CarNotAvailableException.class,
                () -> rentalService.rentCar(cust.getId(), 2, s1, e1),
                "Cannot rent car during maintenance");

        // FR3 booking succeeds with verified licence
        setAuth("alice@example.com", "CUSTOMER");
        Rental rental = rentalService.rentCar(cust.getId(), 1, s1, e1);
        assertEquals(300.0, rental.getBaseAmount(), "Base rental amount = 3 * 100");

        // FR4: Pickup inspection + audit
        setAuth("staff@carrental.com", "STAFF");
        PickupInspectionRequest pickup = new PickupInspectionRequest();
        pickup.setPickupOdometer(10000);
        pickup.setPickupFuelLevel(80.0);
        pickup.setPickupNotes("Clean interior");
        rental = rentalService.recordPickupInspection(rental.getId(), pickup);
        assertTrue("staff@carrental.com".equals(rental.getPickupInspectedBy()), "Pickup audit recorded");
        assertTrue(rental.getPickupInspectedAt() != null, "Pickup timestamp recorded");

        // FR5 & FR6: Return inspection + separate late, fuel, damage charges
        RentalReturnRequest returnReq = new RentalReturnRequest();
        returnReq.setReturnOdometer(10250);
        returnReq.setReturnFuelLevel(60.0); // 20% drop * 5.0 = 100.0
        returnReq.setActualReturnDate(e1.plusDays(2)); // 2 late days * 100 * 1.5 = 300.0
        returnReq.setDamageReported(true);
        returnReq.setDamageDescription("Scratch on rear bumper");
        returnReq.setDamageCharge(150.0);
        returnReq.setExtraCharges(25.0);
        returnReq.setReturnCondition("GOOD_WITH_MINOR_DAMAGE");
        returnReq.setInspectionNotes("Checked on return");

        rental = rentalService.returnCar(rental.getId(), returnReq);
        assertEquals(300.0, rental.getLateFee(), "Late fee");
        assertEquals(100.0, rental.getFuelCharge(), "Fuel charge");
        assertEquals(150.0, rental.getDamageCharge(), "Damage charge");
        assertEquals(575.0, rental.getExtraCharges(), "Total extra charges");
        assertEquals(875.0, rental.getTotalAmount(), "Final total amount");
        assertTrue("staff@carrental.com".equals(rental.getReturnInspectedBy()), "Return audit recorded");

        // FR8: Utilisation & branch analytics
        setAuth("admin@carrental.com", "ADMIN");
        List<CarUtilisationReport> carReports = rentalService.getCarUtilisationReports(s1, e1.plusDays(3));
        assertTrue(carReports.size() == 2, "Car reports cover all 2 cars");
        List<BranchUtilisationReport> branchReports = rentalService.getBranchUtilisationReports(s1, e1.plusDays(3));
        assertTrue(branchReports.size() == 2, "Branch reports cover all 2 branches");
        BranchUtilisationReport b1Report = rentalService.getBranchUtilisationReport(b1.getId(), s1, e1.plusDays(3));
        assertEquals(50.0, b1Report.getAverageUtilisationPercentage(), "Branch 1 utilisation (3/6 days = 50%)");
        assertEquals(875.0, b1Report.getTotalRevenue(), "Branch 1 revenue");

        // Pagination checks
        Pageable carPageable = PaginationUtils.createPageable(
                0, 1, "brand", "asc", java.util.Set.of("id", "brand", "model", "pricePerDay", "available"));
        Page<Car> pagedCars = carService.getAllCars(carPageable);
        assertTrue(pagedCars.getContent().size() == 1, "Paged cars size = 1");
        assertTrue(pagedCars.getTotalElements() == 2, "Paged cars totalElements = 2");
        assertTrue(pagedCars.getTotalPages() == 2, "Paged cars totalPages = 2");
        assertThrows(IllegalArgumentException.class,
                () -> PaginationUtils.createPageable(-1, 10, "id", "asc", java.util.Set.of("id")),
                "Negative page rejected");
        assertThrows(IllegalArgumentException.class,
                () -> PaginationUtils.createPageable(0, 101, "id", "asc", java.util.Set.of("id")),
                "Oversized page rejected");
        assertThrows(IllegalArgumentException.class,
                () -> PaginationUtils.createPageable(0, 10, "invalidField", "asc", java.util.Set.of("id")),
                "Invalid sortBy rejected");

        System.out.println("ALL FR1-FR8 VERIFICATION CHECKS PASSED!");
    }
}
