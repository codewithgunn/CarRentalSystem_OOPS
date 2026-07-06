package com.goarental;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @GetMapping("/dashboard")
    public String showAdminDashboard(Model model) {
        ArrayList<Car> fleet = FileHandler.loadCars();
        ArrayList<RentalRecord> bookings = FileHandler.loadAllRentalRecords();

        double projectedRevenue = 0;
        int activeNow = 0;
        int overdueCount = 0;
        LocalDate today = LocalDate.now();

        for (RentalRecord r : bookings) {
                long days = ChronoUnit.DAYS.between(r.getStartDate(), r.getEndDate());
            if (days <= 0) days = 1; 
            projectedRevenue += (days * r.pricePerDay());

            if (r.getStatus().equals("Booked")) {
                if (!r.getStartDate().isAfter(today) && !r.getEndDate().isBefore(today)) {
                    activeNow++;
                }
                if (r.getEndDate().isBefore(today)) {
                    overdueCount++;
                }
            }
        }

        int utilizationRate = fleet.isEmpty() ? 0 : (int) Math.round(((double) activeNow / fleet.size()) * 100);
        double revenueTarget = 200000.0;

        model.addAttribute("fleet", fleet);
        model.addAttribute("bookings", bookings);
        model.addAttribute("revenue", projectedRevenue);
        model.addAttribute("utilizationRate", utilizationRate);
        model.addAttribute("overdueCount", overdueCount);
        model.addAttribute("activeNow", activeNow);
        model.addAttribute("revenueTarget", revenueTarget);
        
        // Pass dates for Gantt chart (current month 1-30 approx)
        model.addAttribute("today", today);
        model.addAttribute("monthYear", today.getMonth() + " " + today.getYear());

        return "admin-dashboard"; 
    }

    @PostMapping("/add-car")
    public String adminAddCar(@RequestParam String carRegNo,
                              @RequestParam String make,
                              @RequestParam String model,
                              @RequestParam String transmission,
                              @RequestParam double pricePerDay) {
        ArrayList<Car> fleet = FileHandler.loadCars();
        fleet.add(new Car(carRegNo, make, model, transmission, pricePerDay, true));
        FileHandler.saveAllCars(fleet);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/delete-car")
    public String adminDeleteCar(@RequestParam String regNo) {
        ArrayList<Car> fleet = FileHandler.loadCars();
        fleet.removeIf(car -> car.getCarRegNo().equalsIgnoreCase(regNo));
        FileHandler.saveAllCars(fleet);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/toggle-maintenance")
    public String toggleMaintenance(@RequestParam String regNo) throws IOException {
        File maintenanceFile = new File("maintenanceLog.txt");
        if (!maintenanceFile.exists()) maintenanceFile.createNewFile();
        
        List<String> lines = Files.readAllLines(maintenanceFile.toPath());
        if (lines.contains(regNo)) {
            lines.remove(regNo);
        } else {
            lines.add(regNo);
        }
        Files.write(maintenanceFile.toPath(), lines, StandardOpenOption.TRUNCATE_EXISTING);
        
        // Also update car's isAvailable flag for legacy reasons
        ArrayList<Car> fleet = FileHandler.loadCars();
        for (Car c : fleet) {
            if (c.getCarRegNo().equals(regNo)) {
                c.setAvailable(!lines.contains(regNo));
                break;
            }
        }
        FileHandler.saveAllCars(fleet);
        
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/invoice/{bookingId}")
    public void generateInvoice(@PathVariable String bookingId, HttpServletResponse response) throws IOException {
        ArrayList<RentalRecord> bookings = FileHandler.loadAllRentalRecords();
        RentalRecord target = bookings.stream().filter(r -> r.getBookingId().equals(bookingId)).findFirst().orElse(null);
        
        if (target == null) {
            response.sendError(404, "Booking not found");
            return;
        }

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=Invoice-" + bookingId + ".pdf");

        try (Document document = new Document()) {
            PdfWriter.getInstance(document, response.getOutputStream());
            document.open();
            document.add(new Paragraph("GOA CAR RENTAL - INVOICE"));
            document.add(new Paragraph("--------------------------------------------------"));
            document.add(new Paragraph("Booking ID: " + target.getBookingId()));
            document.add(new Paragraph("Customer: " + target.getCustomerUsername()));
            document.add(new Paragraph("Car Reg No: " + target.getCarRegNo()));
            document.add(new Paragraph("Start Date: " + target.getStartDate()));
            document.add(new Paragraph("End Date: " + target.getEndDate()));
            document.add(new Paragraph("Daily Rate: Rs. " + target.getpricePerDay()));
            document.add(new Paragraph("--------------------------------------------------"));
            document.add(new Paragraph("Total Bill (incl. Rs. 3000 deposit): Rs. " + target.getTotalBill()));
            document.add(new Paragraph("Deposit Status: " + target.getDepositStatus()));
            document.add(new Paragraph("Status: " + target.getStatus()));
            document.add(new Paragraph("--------------------------------------------------"));
            document.add(new Paragraph("Thank you for choosing Goa Car Rentals!"));
        } catch (Exception e) {
            response.sendError(500, "Error generating PDF");
        }
    }

    @GetMapping("/export/ledger")
    public void exportLedgerCSV(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=financial-ledger.csv");

        ArrayList<RentalRecord> bookings = FileHandler.loadAllRentalRecords();
        
        try (PrintWriter writer = response.getWriter()) {
            writer.println("Booking ID,Customer,Car Reg No,Gross Revenue,Processing Fee (2%),Held Deposit,Net Payout,Status");
            
            for (RentalRecord r : bookings) {
                    long days = ChronoUnit.DAYS.between(r.getStartDate(), r.getEndDate());
                if (days <= 0) days = 1;
                
                double grossRevenue = (days * r.pricePerDay());
                double processingFee = grossRevenue * 0.02;
                double netPayout = grossRevenue - processingFee;
                double deposit = r.getDepositStatus().equalsIgnoreCase("Held") ? 3000 : 0;
                
                writer.println(
                    r.getBookingId() + "," +
                    r.getCustomerUsername() + "," +
                    r.getCarRegNo() + "," +
                    grossRevenue + "," +
                    processingFee + "," +
                    deposit + "," +
                    netPayout + "," +
                    r.getStatus()
                );
            }
        }
    }
}
