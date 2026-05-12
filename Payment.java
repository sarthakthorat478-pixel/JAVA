package Java_project;

import java.util.Scanner;

public class Payment {

    static void printUpiQr(String paymentData, double amount) {
        System.out.println("\n  +------------------------------------------+");
        System.out.println("  |          SCAN TO PAY  (UPI)              |");
        System.out.println("  +------------------------------------------+");

        int seed = 0;
        for (char ch : paymentData.toCharArray())
            seed = seed * 31 + ch;
        seed = Math.abs(seed);

        int SIZE = 11;
        boolean[][] grid = new boolean[SIZE][SIZE];
        int[][] finderOffsets = {{0, 0}, {0, SIZE - 7}, {SIZE - 7, 0}};

        for (int[] fo : finderOffsets) {
            for (int r = 0; r < 7; r++) {
                for (int col = 0; col < 7; col++) {
                    int rr = fo[0] + r, cc = fo[1] + col;
                    if (rr < SIZE && cc < SIZE)
                        grid[rr][cc] = (r == 0 || r == 6 || col == 0 || col == 6
                                || (r >= 2 && r <= 4 && col >= 2 && col <= 4));
                }
            }
        }

        for (int r = 0; r < SIZE; r++) {
            for (int col = 0; col < SIZE; col++) {
                boolean inFinder = false;
                for (int[] fo : finderOffsets)
                    if (r >= fo[0] && r < fo[0] + 7 && col >= fo[1] && col < fo[1] + 7) {
                        inFinder = true;
                        break;
                    }
                if (!inFinder)
                    grid[r][col] = ((seed >>> ((r * SIZE + col) % 31)) & 1) == 1;
            }
        }

        System.out.println("  +" + "----".repeat(SIZE) + "+");
        for (int r = 0; r < SIZE; r++) {
            System.out.print("  | ");
            for (int col = 0; col < SIZE; col++)
                System.out.print(grid[r][col] ? "██  " : "    ");
            System.out.println("|");
        }
        System.out.println("  +" + "----".repeat(SIZE) + "+");
        System.out.println("  |  Pay To  : CineBook Official UPI        |");
        System.out.printf("  |  Amount  : Rs. %-25.2f|%n", amount);
        System.out.println("  |  UPI ID  : cinebook@upi                 |");
        System.out.println("  |  Ref     : " + String.format("%-30s", paymentData) + "|");
        System.out.println("  +------------------------------------------+");
        System.out.println("  Open any UPI app (GPay/PhonePe/Paytm) and scan above.");
    }

    static boolean isValidUpiId(String upiId) {
        return upiId.matches("^[a-zA-Z0-9.\\-_]{3,}@[a-zA-Z]{2,20}$");
    }

    static boolean isValidCardNumber(String card) {
        if (!card.matches("\\d{16}")) return false;
        int sum = 0;
        boolean alt = false;
        for (int i = card.length() - 1; i >= 0; i--) {
            int n = card.charAt(i) - '0';
            if (alt) { n *= 2; if (n > 9) n -= 9; }
            sum += n;
            alt = !alt;
        }
        return sum % 10 == 0;
    }

    static boolean isValidExpiry(String expiry) {
        if (!expiry.matches("^(0[1-9]|1[0-2])/\\d{2}$")) return false;
        String[] parts = expiry.split("/");
        java.time.YearMonth cardYM = java.time.YearMonth.of(
                Integer.parseInt(parts[1]) + 2000, Integer.parseInt(parts[0]));
        return !cardYM.isBefore(java.time.YearMonth.now());
    }

    static String[] process(Scanner sc, double totalPrice, int ticketRef) throws Exception {
        System.out.println("\n==================== PAYMENT ====================");
        System.out.printf("  Amount to Pay : Rs. %.2f%n", totalPrice);
        System.out.println("=================================================");
        System.out.println("Select Payment Mode:\n  1. UPI\n  2. Debit Card\n  3. Cash");
        System.out.print("Enter choice (1/2/3) : ");
        String choice = sc.nextLine().trim();

        if (choice.equals("1")) {
            System.out.println("\nUPI Options:\n  1. Scan QR Code\n  2. Pay by UPI ID");
            System.out.print("Enter choice (1/2) : ");
            String upiChoice = sc.nextLine().trim();

            if (upiChoice.equals("1")) {
                String ref = String.format("TKT%06dU%d", ticketRef, System.currentTimeMillis() % 10000);
                printUpiQr(ref, totalPrice);
                System.out.print("\nPress ENTER after completing payment...");
                sc.nextLine();
                System.out.println("Payment via UPI Scanner accepted. Reference : " + ref);
                return new String[]{"UPI-SCANNER", ref};

            } else if (upiChoice.equals("2")) {
                System.out.print("Enter UPI ID (e.g. name@okicici) : ");
                String upiId = sc.nextLine().trim();
                if (!isValidUpiId(upiId)) {
                    System.out.println("Invalid UPI ID. Payment failed.");
                    return null;
                }
                System.out.printf("Sending Rs. %.2f to %s ...%n", totalPrice, upiId);
                System.out.print("Confirm on UPI app, then press ENTER : ");
                sc.nextLine();
                System.out.println("Payment accepted from: " + upiId);
                return new String[]{"UPI-ID", upiId};

            } else {
                System.out.println("Invalid option. Payment failed.");
                return null;
            }

        } else if (choice.equals("2")) {
            System.out.print("Enter 16-digit Card Number : ");
            String card = sc.nextLine().trim().replaceAll("\\s+", "");
            if (!isValidCardNumber(card)) {
                System.out.println("Invalid card number. Payment failed.");
                return null;
            }
            System.out.print("Enter Expiry (MM/YY)       : ");
            String expiry = sc.nextLine().trim();
            if (!isValidExpiry(expiry)) {
                System.out.println("Invalid or expired date. Payment failed.");
                return null;
            }
            System.out.print("Enter CVV (3 digits)       : ");
            String cvv = sc.nextLine().trim();
            if (!cvv.matches("\\d{3}")) {
                System.out.println("Invalid CVV. Payment failed.");
                return null;
            }
            String masked = "XXXX-XXXX-XXXX-" + card.substring(12);
            System.out.printf("Processing Rs. %.2f on card %s ...%n", totalPrice, masked);
            System.out.println("Debit Card payment successful.");
            return new String[]{"DEBIT-CARD", masked};

        } else if (choice.equals("3")) {
            System.out.printf("Please pay Rs. %.2f at the counter.%n", totalPrice);
            System.out.print("Has cash been received? (yes/no) : ");
            if (sc.nextLine().trim().equalsIgnoreCase("yes")) {
                System.out.println("Cash payment recorded.");
                return new String[]{"CASH", "COUNTER-CASH"};
            }
            System.out.println("Cash not received. Payment cancelled.");
            return null;

        } else {
            System.out.println("Invalid choice. Payment failed.");
            return null;
        }
    }
}
