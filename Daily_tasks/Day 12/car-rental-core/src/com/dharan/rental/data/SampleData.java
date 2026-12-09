package com.dharan.rental.data;

import com.dharan.rental.model.Branch;
import com.dharan.rental.model.Customer;
import com.dharan.rental.model.DrivingLicence;
import com.dharan.rental.model.Hatchback;
import com.dharan.rental.model.MaintenanceBlock;
import com.dharan.rental.model.Sedan;
import com.dharan.rental.model.Suv;
import com.dharan.rental.model.Vehicle;
import com.dharan.rental.repository.Repository;
import com.dharan.rental.service.AvailabilityService;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class SampleData {

    private SampleData() {
    }

    public static void load(Repository<Vehicle, Integer> vehicles, Repository<Customer, Integer> customers,
                            AvailabilityService availability) {
        Branch chennai = new Branch(1, "Chennai Central", "Chennai");
        Branch coimbatore = new Branch(2, "Coimbatore RS Puram", "Coimbatore");
        Branch madurai = new Branch(3, "Madurai Anna Nagar", "Madurai");

        vehicles.save(new Hatchback(1, chennai, "TN01AA1000", "Maruti Swift", new BigDecimal("1800")));
        vehicles.save(new Hatchback(2, chennai, "TN01KS2370", "Hyundai i20", new BigDecimal("2000")));
        vehicles.save(new Sedan(3, chennai, "TN01UK3740", "Honda City", new BigDecimal("2600")));
        vehicles.save(new Suv(4, chennai, "TN01PB3055", "Hyundai Creta", new BigDecimal("3200")));
        vehicles.save(new Hatchback(5, coimbatore, "TN38QI3192", "Maruti Swift", new BigDecimal("1800")));
        vehicles.save(new Sedan(6, coimbatore, "TN38LZ2507", "Honda City", new BigDecimal("2700")));
        vehicles.save(new Suv(7, coimbatore, "TN38GQ1822", "Mahindra XUV300", new BigDecimal("3000")));
        vehicles.save(new Sedan(8, madurai, "TN59CO1274", "Honda City", new BigDecimal("2500")));
        vehicles.save(new Suv(9, madurai, "TN59HX1959", "Hyundai Creta", new BigDecimal("3100")));

        Customer arun = new Customer(1, "Arun Kumar", "9827058325");
        Customer divya = new Customer(2, "Divya Nair", "9146443419");
        Customer karthik = new Customer(3, "Karthik S", "9942792145");
        Customer meena = new Customer(4, "Meena Lakshmi", "9876501234");
        arun.setLicence(new DrivingLicence("TN0120190012345", LocalDate.of(2039, 5, 14)));
        divya.setLicence(new DrivingLicence("TN3820180098765", LocalDate.of(2038, 2, 3)));
        karthik.setLicence(new DrivingLicence("TN5920120045678", LocalDate.of(2027, 1, 10)));
        customers.save(arun);
        customers.save(divya);
        customers.save(karthik);
        customers.save(meena);

        availability.block(new MaintenanceBlock(3, LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 15), "Service"));
    }
}
