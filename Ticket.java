package Java_project;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Ticket {


    private static boolean isValidDate(String date) {
        if (!date.matches("^\\d{2}/\\d{2}/\\d{4}$")) {
            System.out.println("  Invalid format. Please enter date as DD/MM/YYYY (e.g. 12/05/2026).");
            return false;
        }
        try {
            java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
            java.time.LocalDate chosen = java.time.LocalDate.parse(date, fmt);
            java.time.LocalDate minDate = java.time.LocalDate.of(2026, 5, 9);
            java.time.LocalDate maxDate = java.time.LocalDate.of(2026, 5, 18);
            if (chosen.isBefore(minDate) || chosen.isAfter(maxDate)) {
                System.out.println("  Bookings only available from 09/05/2026 to 18/05/2026.");
                return false;
            }
            return true;
        } catch (Exception e) {
            System.out.println("  Invalid calendar date. Check day/month values.");
            return false;
        }
    }


    static void bookTicket(Scanner sc) throws Exception {

        System.out.println("\n========== BOOK TICKET ==========");


        Movie.showMovies();
        System.out.print("\nEnter Movie ID : ");
        int movieId;
        try {
            movieId = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
            return;
        }

        Connection c = DB.getConnection();
        PreparedStatement ps = c.prepareStatement("SELECT * FROM movies WHERE movie_id = ?");
        ps.setInt(1, movieId);
        ResultSet rs = ps.executeQuery();
        if (!rs.next()) {
            System.out.println("Movie ID not found.");
            c.close();
            return;
        }
        String movieTitle = rs.getString("title");
        c.close();


        String showDate = "";
        while (true) {
            System.out.print("Enter Show Date (DD/MM/YYYY) e.g. 12/05/2026 : ");
            showDate = sc.nextLine().trim();
            if (isValidDate(showDate))
                break;
        }


        boolean showsExist = Theater.showAvailableShows(movieId, showDate);
        if (!showsExist) {
            System.out.println("No shows found for this movie on " + showDate + ". Try another date.");
            return;
        }


        System.out.print("Enter Show ID : ");
        int showId;
        try {
            showId = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
            return;
        }


        int[] showInfo = Theater.validateShow(showId, movieId, showDate);
        if (showInfo == null) {
            System.out.println("Invalid Show ID for this movie/date. Please try again.");
            return;
        }
        int totalSeats = showInfo[1];
        String theaterName = Theater.getTheaterNameByShow(showId);


        System.out.println("\nTheatre Types:");
        System.out.println("  1. GOLD     (Recliner) - Rs. 350 / seat");
        System.out.println("  2. PLATINUM (IMAX)     - Rs. 550 / seat");
        System.out.print("Choose (1/2) : ");
        int theatreChoice;
        try {
            theatreChoice = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
            return;
        }

        String theatreType;
        double pricePerSeat;
        if (theatreChoice == 1) {
            theatreType = "GOLD";
            pricePerSeat = 350.0;
        } else if (theatreChoice == 2) {
            theatreType = "PLATINUM";
            pricePerSeat = 550.0;
        } else {
            System.out.println("Invalid choice.");
            return;
        }


        Theater.displaySeatMap(showId);


        System.out.print("Number of Seats to book (max 10) : ");
        int numSeats;
        try {
            numSeats = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
            return;
        }
        if (numSeats <= 0 || numSeats > 10) {
            System.out.println("Enter seats between 1 and 10.");
            return;
        }


        int alreadyBooked = Theater.getBookedSeatCount(showId);
        int seatsLeft = totalSeats - alreadyBooked;
        if (numSeats > seatsLeft) {
            System.out.println("Not enough seats available. Only " + seatsLeft + " seat(s) left for this show.");
            return;
        }


        List<String> chosenSeats = new ArrayList<>();
        System.out.println("\nEnter seat labels one by one.");
        System.out.println("Format : Row letter (A-J) + Column number (1-12)");
        System.out.println("Example: A1  B5  C12  J9");

        for (int i = 1; i <= numSeats; i++) {
            while (true) {
                System.out.print("  Seat " + i + " : ");
                String label = sc.nextLine().trim().toUpperCase();

                if (!Theater.isValidSeatLabel(label)) {
                    System.out.println("  Invalid seat label. Row must be A-J, column must be 1-12.");
                    continue;
                }
                if (chosenSeats.contains(label)) {
                    System.out
                            .println("  You already selected " + label + " in this booking. Choose a different seat.");
                    continue;
                }

                if (Theater.isPreReservedSeat(label)) {
                    System.out.println("  *** Seat " + label
                            + " is RESERVED and cannot be booked. Please choose another seat. ***");
                    continue;
                }
                if (Theater.isSeatBooked(showId, label)) {
                    System.out.println("  Seat " + label + " is already BOOKED by someone else. Choose another seat.");
                    continue;
                }
                chosenSeats.add(label);
                System.out.println("  Seat " + label + " selected successfully.");
                break;
            }
        }


        double basePrice = pricePerSeat * numSeats;
        double gstAmount = basePrice * DB.GST_RATE;
        double totalPrice = basePrice + gstAmount;
        String seatsDisplay = String.join(", ", chosenSeats);

        System.out.println("\n========== TICKET SUMMARY ==========");
        System.out.println("Movie       : " + movieTitle);
        System.out.println("Theater     : " + theaterName);
        System.out.println("Show Date   : " + showDate);
        System.out.println("Theatre     : " + theatreType);
        System.out.println("Seats       : " + seatsDisplay);
        System.out.printf("Base Price  : Rs. %.2f%n", basePrice);
        System.out.printf("GST (18%%)  : Rs. %.2f%n", gstAmount);
        System.out.printf("Total Price : Rs. %.2f%n", totalPrice);
        System.out.println("=====================================");
        System.out.print("Confirm Booking? (yes/no) : ");

        if (!sc.nextLine().trim().equalsIgnoreCase("yes")) {
            System.out.println("Booking cancelled.");
            return;
        }


        int tempRef = (int) (System.currentTimeMillis() % 999999);
        String[] paymentResult = Payment.process(sc, totalPrice, tempRef);
        if (paymentResult == null) {
            System.out.println("Payment failed. Booking cancelled.");
            return;
        }


        Connection c2 = DB.getConnection();
        PreparedStatement ins = c2
                .prepareStatement("INSERT INTO tickets (user_id, movie_id, show_id, theatre_type, seats, seat_labels, "
                        + "base_price, gst_amount, total_price, payment_mode, payment_detail) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS);
        ins.setInt(1, User.loggedInUserId);
        ins.setInt(2, movieId);
        ins.setInt(3, showId);
        ins.setString(4, theatreType);
        ins.setInt(5, numSeats);
        ins.setString(6, seatsDisplay);
        ins.setDouble(7, basePrice);
        ins.setDouble(8, gstAmount);
        ins.setDouble(9, totalPrice);
        ins.setString(10, paymentResult[0]);
        ins.setString(11, paymentResult[1]);
        ins.executeUpdate();

        ResultSet keys = ins.getGeneratedKeys();
        if (keys.next()) {
            int ticketId = keys.getInt(1);


            Theater.registerBookedSeats(showId, chosenSeats, ticketId);

            System.out.println("\n==========================================");
            System.out.println("  Booking Confirmed!");
            System.out.println("  Ticket ID    : " + ticketId);
            System.out.println("  Movie        : " + movieTitle);
            System.out.println("  Theater      : " + theaterName);
            System.out.println("  Show Date    : " + showDate);
            System.out.println("  Seats        : " + seatsDisplay);
            System.out.println("  Payment Mode : " + paymentResult[0]);
            System.out.println("  Payment Ref  : " + paymentResult[1]);
            System.out.println("==========================================");
        }
        c2.close();
    }


    static void myTickets() throws Exception {
        System.out.println("\n========== MY TICKETS ==========");

        Connection c = DB.getConnection();
        PreparedStatement ps = c
                .prepareStatement("SELECT t.ticket_id, m.title, t.theatre_type, t.seats, t.seat_labels, "
                        + "t.base_price, t.gst_amount, t.total_price, t.payment_mode, "
                        + "t.payment_detail, t.status, t.booking_date, t.show_id " + "FROM tickets t "
                        + "JOIN movies m ON t.movie_id = m.movie_id "
                        + "WHERE t.user_id = ? AND t.status != 'CANCELLED'");
        ps.setInt(1, User.loggedInUserId);
        ResultSet rs = ps.executeQuery();

        boolean found = false;
        while (rs.next()) {
            found = true;
            int showId = rs.getInt("show_id");
            String showSummary = (showId > 0) ? Theater.getShowSummary(showId) : "N/A";

            System.out.println("\nTicket ID    : " + rs.getInt("ticket_id"));
            System.out.println("Movie        : " + rs.getString("title"));
            System.out.println("Show         : " + showSummary);
            System.out.println("Theatre      : " + rs.getString("theatre_type"));
            System.out.println("Seats        : " + rs.getString("seat_labels"));
            System.out.printf("Base Price   : Rs. %.2f%n", rs.getDouble("base_price"));
            System.out.printf("GST (18%%)   : Rs. %.2f%n", rs.getDouble("gst_amount"));
            System.out.printf("Total Price  : Rs. %.2f%n", rs.getDouble("total_price"));
            System.out.println("Payment Mode : " + rs.getString("payment_mode"));
            System.out.println("Payment Ref  : " + rs.getString("payment_detail"));
            System.out.println("Status       : " + rs.getString("status"));
            System.out.println("Booked On    : " + rs.getTimestamp("booking_date"));
            System.out.println("-------------------------------------------");
        }
        if (!found)
            System.out.println("You have no active tickets.");
        c.close();
    }


    static void cancelTicket(Scanner sc) throws Exception {
        System.out.println("\n========== CANCEL TICKET ==========");
        myTickets();

        System.out.print("\nEnter Ticket ID to cancel (or 0 to cancel all) : ");
        int ticketId;
        try {
            ticketId = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Enter a number.");
            return;
        }

        Connection c = DB.getConnection();


        if (ticketId == 0) {
            System.out.print("Are you sure you want to cancel ALL your tickets? (yes/no) : ");
            if (!sc.nextLine().trim().equalsIgnoreCase("yes")) {
                System.out.println("Operation cancelled.");
                c.close();
                return;
            }


            PreparedStatement getAll = c
                    .prepareStatement("SELECT ticket_id FROM tickets WHERE user_id = ? AND status = 'BOOKED'");
            getAll.setInt(1, User.loggedInUserId);
            ResultSet allRs = getAll.executeQuery();

            int count = 0;
            List<Integer> ids = new ArrayList<>();
            while (allRs.next())
                ids.add(allRs.getInt("ticket_id"));

            for (int tid : ids) {

                Theater.freeSeatsByTicketId(tid);

                PreparedStatement del = c.prepareStatement("DELETE FROM tickets WHERE ticket_id = ?");
                del.setInt(1, tid);
                del.executeUpdate();
                count++;
            }

            System.out.println(count + " ticket(s) cancelled and removed successfully.");
            System.out.println("Your ticket list is now empty.");
            c.close();
            return;
        }


        PreparedStatement check = c.prepareStatement("SELECT status FROM tickets WHERE ticket_id = ? AND user_id = ?");
        check.setInt(1, ticketId);
        check.setInt(2, User.loggedInUserId);
        ResultSet rs = check.executeQuery();

        if (!rs.next()) {
            System.out.println("Ticket not found or does not belong to you.");
            c.close();
            return;
        }
        if (rs.getString("status").equals("CANCELLED")) {
            System.out.println("This ticket is already cancelled.");
            c.close();
            return;
        }


        Theater.freeSeatsByTicketId(ticketId);


        PreparedStatement del = c.prepareStatement("DELETE FROM tickets WHERE ticket_id = ?");
        del.setInt(1, ticketId);
        del.executeUpdate();

        System.out.println("Ticket " + ticketId + " has been cancelled and removed successfully.");
        System.out.println("Seats are now available for others.");
        c.close();
    }
}

