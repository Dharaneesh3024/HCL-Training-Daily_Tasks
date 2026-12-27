package com.carrental.mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.carrental.exception.BranchNotFoundException;
import com.carrental.exception.CarNotFoundException;
import com.carrental.model.Branch;
import com.carrental.model.Car;
import com.carrental.repository.BranchRepository;
import com.carrental.repository.CarRepository;
import com.carrental.repository.MaintenanceRepository;
import com.carrental.repository.RentalRepository;
import com.carrental.service.CarService;

/**
 * Demonstrates Mockito core concepts with CarService:
 * - Mocks (@Mock, @InjectMocks, @ExtendWith(MockitoExtension.class))
 * - Stubbing (when(...).thenReturn(...))
 * - Behavior verification (verify, times, never, verifyNoInteractions)
 * - Argument captors (@Captor, ArgumentCaptor)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CarService Tests")
class CarServiceTest {

    @Mock
    private CarRepository carRepository;

    @Mock
    private RentalRepository rentalRepository;

    @Mock
    private MaintenanceRepository maintenanceRepository;

    @Mock
    private BranchRepository branchRepository;

    @InjectMocks
    private CarService carService;

    @Captor
    private ArgumentCaptor<Car> carCaptor;

    @Test
    @DisplayName("Stubbing & ArgumentCaptor: addCar should resolve branch and save car")
    void addCarShouldResolveBranchAndCaptureSavedCar() {
        // Arrange
        Branch branchRef = new Branch();
        branchRef.setId(1);

        Branch managedBranch = new Branch("Airport Terminal", "Airport Rd", "Bengaluru", "080-41113300");
        managedBranch.setId(1);

        Car inputCar = new Car(10, "Toyota", "Innova", 3500.0, true);
        inputCar.setBranch(branchRef);

        // Stubbing repository responses
        when(branchRepository.findById(1)).thenReturn(Optional.of(managedBranch));
        when(carRepository.save(any(Car.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Car saved = carService.addCar(inputCar);

        // Assert + ArgumentCaptor
        verify(carRepository, times(1)).save(carCaptor.capture());
        Car capturedCar = carCaptor.getValue();

        assertNotNull(saved);
        assertEquals(10, capturedCar.getId());
        assertEquals("Toyota", capturedCar.getBrand());
        assertEquals("Airport Terminal", capturedCar.getBranch().getName());
        verify(branchRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Behavior Verification: addCar should not save when branch does not exist")
    void addCarShouldNotSaveWhenBranchMissing() {
        // Arrange
        Branch missingBranch = new Branch();
        missingBranch.setId(999);

        Car inputCar = new Car(11, "Honda", "City", 2200.0, true);
        inputCar.setBranch(missingBranch);

        when(branchRepository.findById(999)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(BranchNotFoundException.class, () -> carService.addCar(inputCar));

        // Verify save() was NEVER called
        verify(carRepository, never()).save(any(Car.class));
        verifyNoInteractions(rentalRepository, maintenanceRepository);
    }

    @Test
    @DisplayName("Stubbing & Verification: deleteCar should reject cars linked to rentals")
    void deleteCarShouldThrowWhenLinkedToRental() {
        // Arrange
        Car existing = new Car(5, "Hyundai", "Creta", 2800.0, true);
        when(carRepository.findById(5)).thenReturn(Optional.of(existing));
        when(rentalRepository.existsByCarId(5)).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> carService.deleteCar(5));
        verify(carRepository, never()).deleteById(any(Integer.class));
    }

    @Test
    @DisplayName("Stubbing: getCar should throw CarNotFoundException when ID is absent")
    void getCarShouldThrowWhenNotFound() {
        when(carRepository.findById(404)).thenReturn(Optional.empty());

        assertThrows(CarNotFoundException.class, () -> carService.getCar(404));
        verify(carRepository, times(1)).findById(404);
    }

    @Test
    @DisplayName("Stubbing & Verification: date+branch search filters out rented or maintained cars")
    void getAvailableCarsByBranchAndDatesShouldFilterConflicts() {
        // Arrange
        LocalDate start = LocalDate.now().plusDays(2);
        LocalDate end = LocalDate.now().plusDays(5);

        Car availableCar = new Car(1, "Maruti", "Swift", 1500.0, true);
        Car rentedCar = new Car(2, "Kia", "Seltos", 2900.0, true);
        Car maintenanceCar = new Car(3, "Mahindra", "XUV700", 4200.0, true);

        when(branchRepository.existsById(1)).thenReturn(true);
        when(carRepository.findByBranchId(1)).thenReturn(List.of(availableCar, rentedCar, maintenanceCar));

        when(rentalRepository.checkOverlap(1, start, end)).thenReturn(false);
        when(maintenanceRepository.checkMaintenanceOverlap(1, start, end)).thenReturn(false);

        when(rentalRepository.checkOverlap(2, start, end)).thenReturn(true);

        when(rentalRepository.checkOverlap(3, start, end)).thenReturn(false);
        when(maintenanceRepository.checkMaintenanceOverlap(3, start, end)).thenReturn(true);

        // Act
        List<Car> result = carService.getAvailableCarsByBranchAndDates(1, start, end);

        // Assert
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getId());
        assertTrue(result.get(0).isAvailable());

        verify(branchRepository).existsById(1);
        verify(rentalRepository).checkOverlap(1, start, end);
        verify(rentalRepository).checkOverlap(2, start, end);
        verify(maintenanceRepository).checkMaintenanceOverlap(3, start, end);
    }
}
