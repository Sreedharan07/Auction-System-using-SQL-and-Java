package com.example;

import java.util.Scanner;

public class OnlineAuctionSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Auction auction = new Auction();

        System.out.println("Welcome to Online Auction System (Maven version)");
        System.out.print("Username: ");
        String username = sc.nextLine();
        System.out.print("Password: ");
        String password = sc.nextLine();

        User user = Auth.login(username, password);
        if (user == null) {
            System.out.println("Invalid credentials. Exiting.");
            sc.close();
            return;
        }

        System.out.println("Logged in as: " + user);

        switch (user.role) {
            case "SELLER" -> runSeller(sc, auction, user);
            case "BIDDER" -> runBidder(sc, auction, user);
            case "MANAGER" -> runManager(sc, auction, user);
            default -> System.out.println("Unknown role.");
        }
        sc.close();
    }

    static void runSeller(Scanner sc, Auction auction, User user) {
        System.out.println("[Seller] Welcome, " + user.username + "!");
        while (true) {
            System.out.print("[Seller] Enter Item Name (or 'exit'): ");
            String name = sc.nextLine();
            if (name.equalsIgnoreCase("exit")) break;

            System.out.print("[Seller] Enter Base Price: ");
            double price = sc.nextDouble();
            sc.nextLine();

            auction.addItem(name, price);
            System.out.println("[Seller] " + user.username + " added item '" + name + "' successfully.");
        }
    }

    static void runBidder(Scanner sc, Auction auction, User user) {
        System.out.print("[Bidder] Hello " + user.username + ". Press Enter to continue...");
        sc.nextLine();

        // Improved display thread: interruptible and efficient
        Thread displayThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    synchronized (auction) {
                        auction.showItems();
                    }
                    Thread.sleep(4000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); // Restore interrupt flag
                }
            }
        });
        displayThread.setDaemon(true);
        displayThread.start();

        while (true) {
            System.out.print("[Bidder] Enter Item ID to bid (or 0 to exit): ");
            int id = sc.nextInt();
            if (id == 0) break;

            System.out.print("[Bidder] Enter your bid amount: ");
            double bid = sc.nextDouble();
            sc.nextLine();

            auction.placeBid(id, user.username, bid);
        }

        displayThread.interrupt(); // Stop background thread cleanly
    }

    static void runManager(Scanner sc, Auction auction, User user) {
        System.out.println("[Manager] Welcome, " + user.username + "!");
        while (true) {
            auction.showItems();
            System.out.print("[Manager] Enter Item ID to approve (0 to exit): ");
            int id = sc.nextInt();
            if (id == 0) break;
            auction.approveItem(id);
            System.out.println("[Manager] " + user.username + " approved item ID " + id + ".");
        }
    }
}
