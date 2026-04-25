package com.parking.demo;

import com.parking.enums.VehicleType;
import com.parking.exception.NoSpotAvailableException;
import com.parking.model.Payment;
import com.parking.model.Ticket;
import com.parking.model.Vehicle;
import com.parking.service.ParkingLotFactory;
import com.parking.service.ParkingLotFacade;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;


public class ParkingLotDemo {

    public static void main(String[] args) throws InterruptedException {

        ParkingLotFacade lot =
                new ParkingLotFacade(ParkingLotFactory.buildDefaultLot());

       

        Vehicle bike1 = new Vehicle("MH12-AB-1234", VehicleType.MOTORCYCLE, "Arjun");
        Vehicle car1  = new Vehicle("MH14-CD-5678", VehicleType.CAR,        "Priya");
        Vehicle bus1  = new Vehicle("MH20-EF-9012", VehicleType.BUS,        "Ravi Transport");

        Ticket bikeTicket = lot.checkIn(bike1);
        Ticket carTicket  = lot.checkIn(car1);
        Ticket busTicket  = lot.checkIn(bus1);

        lot.printAvailability();

        
        Thread.sleep(50);

        Payment bikePayment = lot.checkOut(bikeTicket.getTicketId(), Payment.Method.UPI);
        Payment carPayment  = lot.checkOut(carTicket.getTicketId(),  Payment.Method.CARD);
        Payment busPayment  = lot.checkOut(busTicket.getTicketId(),  Payment.Method.CASH);

        System.out.println("\n  Payment receipts:");
        System.out.println("  " + bikePayment);
        System.out.println("  " + carPayment);
        System.out.println("  " + busPayment);

        lot.printAvailability();

       
        

        Vehicle car2 = new Vehicle("DL01-GH-3456", VehicleType.CAR, "Sneha");
        lot.checkIn(car2);
        Thread.sleep(30);
        Payment p2 = lot.checkOutByPlate("DL01-GH-3456", Payment.Method.UPI);
        System.out.println("  " + p2);

      
       

        
        List<Ticket> busTickets = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            try {
                Vehicle bus = new Vehicle("BUS-TEST-" + i, VehicleType.BUS, "Fleet-" + i);
                busTickets.add(lot.checkIn(bus));
            } catch (NoSpotAvailableException ex) {
                System.out.println("  [REJECTED] " + ex.getMessage());
            }
        }

       
        try {
            lot.checkIn(new Vehicle("EXTRA-BUS-01", VehicleType.BUS, "OverLimit"));
        } catch (NoSpotAvailableException ex) {
            System.out.println("  [REJECTED as expected] " + ex.getMessage());
        }

     
        for (Ticket t : busTickets) {
            lot.checkOut(t.getTicketId(), Payment.Method.CASH);
        }
        lot.printAvailability();

       
        printSection("4. Concurrency stress test — 20 threads check in simultaneously");

        int threadCount = 20;
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch  latch = new CountDownLatch(1);
        AtomicInteger   successCount = new AtomicInteger(0);
        AtomicInteger   rejectedCount = new AtomicInteger(0);
        List<Future<Ticket>> futures = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            final int idx = i;
            futures.add(pool.submit(() -> {
                latch.await();   // all threads start at the same instant
                VehicleType type = VehicleType.values()[idx % 3];
                Vehicle v = new Vehicle("STRESS-" + idx, type, "Driver-" + idx);
                try {
                    Ticket t = lot.checkIn(v);
                    successCount.incrementAndGet();
                    return t;
                } catch (NoSpotAvailableException ex) {
                    rejectedCount.incrementAndGet();
                    return null;
                }
            }));
        }

        latch.countDown();   // release all threads simultaneously
        pool.shutdown();
        pool.awaitTermination(10, TimeUnit.SECONDS);

        System.out.printf("  Threads: %d | Checked-in: %d | Rejected (lot full): %d%n",
                threadCount, successCount.get(), rejectedCount.get());

        // Check out all successfully parked vehicles
        for (Future<Ticket> f : futures) {
            try {
                Ticket t = f.get();
                if (t != null) lot.checkOut(t.getTicketId(), Payment.Method.CARD);
            } catch (ExecutionException ignored) { }
        }

        lot.printAvailability();

       
        printSection("Revenue summary");
        System.out.printf("  Total revenue collected: ₹%.2f%n%n", lot.totalRevenue());
    }

    

    private static void printBanner(String title) {
        String line = "═".repeat(title.length() + 4);
        System.out.println("\n╔" + line + "╗");
        System.out.println("║  " + title + "  ║");
        System.out.println("╚" + line + "╝\n");
    }

    private static void printSection(String title) {
        System.out.println("\n── " + title + " " + "─".repeat(Math.max(0, 55 - title.length())));
    }
}
