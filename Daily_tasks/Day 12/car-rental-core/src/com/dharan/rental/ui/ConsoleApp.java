package com.dharan.rental.ui;

import com.dharan.rental.exception.NotFoundException;
import com.dharan.rental.exception.RentalException;
import com.dharan.rental.model.Bill;
import com.dharan.rental.model.Booking;
import com.dharan.rental.model.Customer;
import com.dharan.rental.model.ExtraCharge;
import com.dharan.rental.model.Vehicle;
import com.dharan.rental.repository.Repository;
import com.dharan.rental.service.AvailabilityService;
import com.dharan.rental.service.BookingService;
import com.dharan.rental.service.RentalService;
import com.dharan.rental.service.WaitlistService;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

public class ConsoleApp {

    private final InputHelper in;
    private final PrintStream out;
    private final Repository<Vehicle, Integer> vehicles;
    private final Repository<Customer, Integer> customers;
    private final Repository<Booking, Integer> bookings;
    private final AvailabilityService availability;
    private final BookingService bookingService;
    private final RentalService rentalService;
    private final WaitlistService waitlist;

    public ConsoleApp(InputHelper in, PrintStream out, Repository<Vehicle, Integer> vehicles,
                      Repository<Customer, Integer> customers, Repository<Booking, Integer> bookings,
                      AvailabilityService availability, BookingService bookingService,
                      RentalService rentalService, WaitlistService waitlist) {
        this.in = in;
        this.out = out;
        this.vehicles = vehicles;
        this.customers = customers;
        this.bookings = bookings;
        this.availability = availability;
        this.bookingService = bookingService;
        this.rentalService = rentalService;
        this.waitlist = waitlist;
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            try {
                running = handle(in.number("Choose"));
            } catch (RentalException e) {
                out.println("Could not complete: " + e.getMessage());
            } catch (NumberFormatException e) {
                out.println("Please enter a valid number");
            } catch (DateTimeParseException e) {
                out.println("Please enter the date as yyyy-mm-dd");
            } catch (NoSuchElementException e) {
                running = false;
            }
        }
        out.println("Goodbye");
    }

    private void printMenu() {
        out.println();
        out.println("=== Car Rental ===");
        out.println("1. List fleet");
        out.println("2. Search available vehicles");
        out.println("3. Upload licence details");
        out.println("4. Book a vehicle");
        out.println("5. Record pickup");
        out.println("6. Record return and print bill");
        out.println("7. View bookings");
        out.println("8. View waitlist");
        out.println("0. Exit");
    }

    private boolean handle(int choice) throws RentalException {
        switch (choice) {
            case 1 -> listFleet();
            case 2 -> search();
            case 3 -> uploadLicence();
            case 4 -> book();
            case 5 -> pickup();
            case 6 -> returnVehicle();
            case 7 -> listBookings();
            case 8 -> showWaitlist();
            case 0 -> {
                return false;
            }
            default -> out.println("Unknown option");
        }
        return true;
    }

    private void listFleet() {
        vehicles.findAll().stream().sorted(Comparator.comparing((Vehicle v) -> v.getBranch().city())
                .thenComparing(Comparator.naturalOrder())).forEach(out::println);
    }

    private void search() throws RentalException {
        LocalDate start = in.date("Pick-up date");
        LocalDate end = in.date("Return date");
        String city = in.text("City (blank for all)");
        List<Vehicle> found = availability.search(start, end, city);
        if (found.isEmpty()) {
            out.println("No vehicles are free for that period");
            if (in.yes("Join the waitlist")) {
                int customerId = in.number("Customer id");
                Customer customer = customers.findById(customerId)
                        .orElseThrow(() -> new NotFoundException("No customer with id " + customerId));
                out.println("Added to the waitlist at position " + waitlist.join(customer, start, end));
            }
            return;
        }
        out.println(found.size() + " vehicle(s) available, cheapest first:");
        found.forEach(out::println);
    }

    private void uploadLicence() throws RentalException {
        int customerId = in.number("Customer id");
        String number = in.text("Licence number");
        LocalDate expiry = in.date("Licence expiry");
        bookingService.registerLicence(customerId, number, expiry);
        out.println("Licence saved");
    }

    private void book() throws RentalException {
        int customerId = in.number("Customer id");
        int vehicleId = in.number("Vehicle id");
        LocalDate start = in.date("Pick-up date");
        LocalDate end = in.date("Return date");
        Booking booking = bookingService.book(customerId, vehicleId, start, end);
        out.println("Booked: " + booking);
    }

    private void pickup() throws RentalException {
        int bookingId = in.number("Booking id");
        String staff = in.text("Staff name");
        LocalDate date = in.date("Pickup date");
        int odometer = in.number("Odometer (km)");
        int fuel = in.number("Fuel (%)");
        rentalService.recordPickup(bookingId, staff, date, odometer, fuel);
        out.println("Pickup recorded, booking is now ACTIVE");
    }

    private void returnVehicle() throws RentalException {
        int bookingId = in.number("Booking id");
        String staff = in.text("Staff name");
        LocalDate date = in.date("Return date");
        int odometer = in.number("Odometer (km)");
        int fuel = in.number("Fuel (%)");
        String notes = in.text("Inspection notes");
        BigDecimal damage = in.amount("Damage charge (0 if none)");
        Bill bill = rentalService.recordReturn(bookingId, staff, date, odometer, fuel, notes, damage);
        printBill(bill);
    }

    private void printBill(Bill bill) {
        Booking booking = bill.booking();
        out.println();
        out.println("----- Bill for booking #" + booking.getId() + " -----");
        out.println("Customer : " + booking.getCustomer().getName());
        out.println("Vehicle  : " + booking.getVehicle().getPlate() + " " + booking.getVehicle().getModel());
        out.println("Rental   : " + booking.days() + " day(s) x Rs " + booking.getVehicle().getDailyRate()
                .toPlainString() + " = Rs " + bill.rental().toPlainString());
        if (bill.extras().isEmpty()) {
            out.println("Extras   : none");
        }
        for (ExtraCharge extra : bill.extras()) {
            out.println(String.format("Extra    : %-10s Rs %s (%s)", extra.type(), extra.amount().toPlainString(),
                    extra.reason()));
        }
        out.println("Total    : Rs " + bill.total().toPlainString());
    }

    private void listBookings() {
        List<Booking> all = bookings.findAll();
        if (all.isEmpty()) {
            out.println("No bookings yet");
            return;
        }
        all.forEach(out::println);
    }

    private void showWaitlist() {
        List<WaitlistService.Entry> entries = waitlist.entries();
        if (entries.isEmpty()) {
            out.println("Waitlist is empty");
            return;
        }
        int position = 1;
        for (WaitlistService.Entry entry : entries) {
            out.println(position++ + ". " + entry.customer().getName() + "  " + entry.start() + " to " + entry.end());
        }
    }
}
