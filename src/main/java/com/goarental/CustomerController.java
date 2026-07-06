package com.goarental;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.io.*;
import java.security.Principal;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class CustomerController {

    @GetMapping("/customer/dashboard")
    public String showDashboard(
            @RequestParam(required = false) String transmission,
            @RequestParam(required = false) String make,
            @RequestParam(required = false) Double maxPrice,
            Model model) {

        ArrayList<Car> completeFleet = FileHandler.loadCars();
        ArrayList<Car> displayFleet = new ArrayList<>();

        for (Car c : completeFleet) {
            // Apply Filters
            if (transmission != null && !transmission.isEmpty() && !c.getTransmission().equalsIgnoreCase(transmission)) continue;
            if (make != null && !make.isEmpty() && !c.getMake().equalsIgnoreCase(make)) continue;
            if (maxPrice != null && c.getPricePerDay() > maxPrice) continue;
            
            // Only add available cars to dashboard
            if (c.isAvailable()) {
                displayFleet.add(c);
            }
        }

        model.addAttribute("fleet", displayFleet);
        return "customer-dashboard"; 
    }

    @GetMapping("/customer/checkout")
    public String showCheckoutPage(@RequestParam String carRegNo, Model model) {
        ArrayList<Car> completeFleet = FileHandler.loadCars();
        Car selectedCar = completeFleet.stream()
                .filter(c -> c.getCarRegNo().equals(carRegNo))
                .findFirst()
                .orElse(null);
                
        if (selectedCar == null) {
            return "redirect:/customer/dashboard?error=Car+not+found";
        }

        // Get unavailable dates
        ArrayList<RentalRecord> activeBookings = FileHandler.loadAllRentalRecords();
        List<String> unavailableDates = activeBookings.stream()
                .filter(r -> r.getCarRegNo().equals(carRegNo) && r.getStatus().equals("Booked"))
                .flatMap(r -> r.getStartDate().datesUntil(r.getEndDate().plusDays(1)).map(LocalDate::toString))
                .collect(Collectors.toList());

        model.addAttribute("car", selectedCar);
        model.addAttribute("unavailableDates", unavailableDates);
        return "booking-checkout";
    }

    @PostMapping("/customer/book")
    public String processWebBooking(@RequestParam String carRegNo, 
                                    @RequestParam String startDate, 
                                    @RequestParam String endDate, 
                                    @RequestParam String licenseNumber,
                                    @RequestParam String customerName,
                                    @RequestParam String phoneNumber,
                                    @RequestParam String emailAddress,
                                    Principal principal,
                                    Model model) {
        
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        
        // True Calendar Availability Check
        ArrayList<RentalRecord> activeBookings = FileHandler.loadAllRentalRecords();
        for (RentalRecord r : activeBookings) {
            if (r.getCarRegNo().equals(carRegNo) && r.getStatus().equals("Booked")) {
                // Check for overlapping dates
                if (!start.isAfter(r.getEndDate()) && !end.isBefore(r.getStartDate())) {
                    return "redirect:/customer/checkout?carRegNo=" + carRegNo + "&error=Dates+Already+Booked";
                }
            }
        }

        // Fetch the daily rate
        ArrayList<Car> fleet = FileHandler.loadCars();
        double dailyRate = 0;
        for (Car c : fleet) {
            if (c.getCarRegNo().equals(carRegNo)) {
                dailyRate = c.getPricePerDay();
                break;
            }
        }

        // Peak Season Pricing (20% bump in December and January)
        if (start.getMonth() == Month.DECEMBER || start.getMonth() == Month.JANUARY ||
            end.getMonth() == Month.DECEMBER || end.getMonth() == Month.JANUARY) {
            dailyRate = dailyRate * 1.20;
        }

        // Generate custom booking tracking record
        String bId = "BK" + (System.currentTimeMillis() % 100000);
        RentalRecord record = new RentalRecord(bId, principal.getName(), carRegNo, start, end, dailyRate, licenseNumber, customerName, phoneNumber, emailAddress);
        
        // Save to the file database log
        try (PrintWriter out = new PrintWriter(new FileWriter("rentalStatusList.txt", true))) {
            out.println(record.toFileString());
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "redirect:/customer/dashboard?success=Booking+Confirmed";
    }
}