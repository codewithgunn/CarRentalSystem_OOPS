package com.goarental;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class FileHandler {

    public static ArrayList<Car> loadCars() {
        ArrayList<Car> cars = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader("carlist.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                cars.add(new Car(data[0], data[1], data[2], data[3], Double.parseDouble(data[4]), Boolean.parseBoolean(data[5])));
            }
        } catch (IOException e) {
            System.err.println("Error reading carlist.txt: " + e.getMessage());
        }
        return cars;
    }

    public static void saveAllCars(ArrayList<Car> fleet) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("carlist.txt"))) {
            for (Car c : fleet) {
                pw.println(c.getCarRegNo() + "," + c.getMake() + "," + c.getModel() + "," + 
                           c.getTransmission() + "," + c.getPricePerDay() + "," + c.isAvailable());
            }
        } catch (IOException e) {
            System.err.println("Error saving car dataset changes: " + e.getMessage());
        }
    }

    public static boolean registerCustomer(String username, String password, String fullName) {
        try (PrintWriter out = new PrintWriter(new FileWriter("customerAccount.txt", true))) {
            out.println(username + "," + password + "," + fullName);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static ArrayList<RentalRecord> loadAllRentalRecords() {
        ArrayList<RentalRecord> records = new ArrayList<>();
        File file = new File("rentalStatusList.txt");
        
        if (!file.exists()) {
            return records;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                
                String[] data = line.split(",");
                if (data.length >= 6) {
                    String bId = data[0];
                    String user = data[1];
                    String regNo = data[2];
                    LocalDate start = LocalDate.parse(data[3]);
                    LocalDate end = LocalDate.parse(data[4]);
                    double totalBill = Double.parseDouble(data[5]);
                    String status = (data.length >= 7) ? data[6] : "Booked";
                    double pricePerDay = (data.length >= 8) ? Double.parseDouble(data[7]) : 0;
                    String licenseNumber = (data.length >= 9) ? data[8] : "N/A";
                    String depositStatus = (data.length >= 10) ? data[9] : "N/A";
                    String customerName = (data.length >= 11) ? data[10] : "N/A";
                    String phoneNumber = (data.length >= 12) ? data[11] : "N/A";
                    String emailAddress = (data.length >= 13) ? data[12] : "N/A";
                    
                    records.add(new RentalRecord(bId, user, regNo, start, end, totalBill, status, pricePerDay, licenseNumber, depositStatus, customerName, phoneNumber, emailAddress));
                }
            }
        } catch (Exception e) {
            System.err.println("Error reading booking ledger: " + e.getMessage());
        }
        return records;
    }

    public static void processReturn(String bookingId, String carRegNo) {
        ArrayList<Car> fleet = loadCars();
        for (Car car : fleet) {
            if (car.getCarRegNo().equals(carRegNo)) {
                car.setAvailable(true);
                break;
            }
        }
        saveAllCars(fleet);

        ArrayList<String> updatedRecords = new ArrayList<>();
        double earnings = 0;

        try (BufferedReader br = new BufferedReader(new FileReader("rentalStatusList.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data[0].equals(bookingId)) {
                    data[6] = "Returned";
                    earnings = Double.parseDouble(data[5]);
                    line = String.join(",", data);
                }
                updatedRecords.add(line);
            }
        } catch (IOException e) { e.printStackTrace(); }

        try (PrintWriter out = new PrintWriter(new FileWriter("rentalStatusList.txt"))) {
            for (String r : updatedRecords) out.println(r);
        } catch (IOException e) { e.printStackTrace(); }

        try (PrintWriter out = new PrintWriter(new FileWriter("report.txt", true))) {
            out.println("RETURNED," + bookingId + ",Earnings:" + earnings + ",Date:" + LocalDate.now());
        } catch (IOException e) { e.printStackTrace(); }
    }
}