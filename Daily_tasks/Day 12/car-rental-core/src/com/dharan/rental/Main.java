package com.dharan.rental;

import com.dharan.rental.data.SampleData;
import com.dharan.rental.model.Booking;
import com.dharan.rental.model.Customer;
import com.dharan.rental.model.Vehicle;
import com.dharan.rental.repository.InMemoryRepository;
import com.dharan.rental.repository.Repository;
import com.dharan.rental.service.AvailabilityService;
import com.dharan.rental.service.BillingService;
import com.dharan.rental.service.BookingService;
import com.dharan.rental.service.RentalService;
import com.dharan.rental.service.WaitlistService;
import com.dharan.rental.service.charge.ExcessKmPolicy;
import com.dharan.rental.service.charge.FuelPolicy;
import com.dharan.rental.service.charge.LateFeePolicy;
import com.dharan.rental.ui.ConsoleApp;
import com.dharan.rental.ui.InputHelper;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Repository<Vehicle, Integer> vehicles = new InMemoryRepository<>(Vehicle::getId);
        Repository<Customer, Integer> customers = new InMemoryRepository<>(Customer::getId);
        Repository<Booking, Integer> bookings = new InMemoryRepository<>(Booking::getId);

        AvailabilityService availability = new AvailabilityService(vehicles, bookings);
        SampleData.load(vehicles, customers, availability);

        BookingService bookingService = new BookingService(customers, vehicles, bookings, availability);
        BillingService billing = new BillingService(List.of(new LateFeePolicy(), new FuelPolicy(), new ExcessKmPolicy()));
        RentalService rentalService = new RentalService(bookingService, billing);

        try (Scanner scanner = new Scanner(System.in)) {
            InputHelper input = new InputHelper(scanner, System.out);
            new ConsoleApp(input, System.out, vehicles, customers, bookings, availability, bookingService,
                    rentalService, new WaitlistService()).run();
        }
    }
}
