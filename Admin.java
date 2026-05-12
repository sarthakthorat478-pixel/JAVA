package Java_project;

import java.sql.*;
import java.util.Scanner;

/**
 * Admin-only operations. Every public entry point here re-checks
 * {@link User#isAdmin()} so that even if these methods are ever called
 * from the wrong place, a non-admin session cannot execute them.
 */
public class Admin {

    /** Guard used at the top of every admin operation. */
    private static boolean ensureAdmin() {
        if (!User.isAdmin()) {
            System.out.println("Access denied. Admin privileges required.");
            return false;
        }
        return true;
    }

    // -----------------------------------------------------------------
    // 1. View all registered users
    // -----------------------------------------------------------------
    static void viewAllUsers() throws Exception {
        if (!ensureAdmin()) return;

        Connection c = DB.getConnection();
        ResultSet rs = c.createStatement()
                .executeQuery("SELECT user_id, username, email, role FROM users ORDER BY user_id");

        System.out.println("\n+----+----------------------+------------------------------+--------+");
        System.out.println("| ID | Username             | Email                        | Role   |");
        System.out.println("+----+----------------------+------------------------------+--------+");
        boolean any = false;
        while (rs.next()) {
            any = true;
            String email = rs.getString("email");
            if (email == null) email = "-";
            System.out.printf("| %-2d | %-20s | %-28s | %-6s |%n",
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    email,
                    rs.getString("role"));
        }
        System.out.println("+----+----------------------+------------------------------+--------+");
        if (!any) System.out.println("No users found.");
        c.close();
    }

    // -----------------------------------------------------------------
    // 2. View all bookings (across every user)
    // -----------------------------------------------------------------
    static void viewAllBookings() throws Exception {
        if (!ensureAdmin()) return;

        Connection c = DB.getConnection();
        ResultSet rs = c.createStatement().executeQuery(
                "SELECT t.ticket_id, u.username, m.title, t.theatre_type, t.seats, "
                        + "t.seat_labels, t.total_price, t.payment_mode, t.status, t.booking_date "
                        + "FROM tickets t "
                        + "JOIN users u  ON t.user_id  = u.user_id "
                        + "JOIN movies m ON t.movie_id = m.movie_id "
                        + "ORDER BY t.booking_date DESC");

        boolean any = false;
        System.out.println("\n========== ALL BOOKINGS ==========");
        while (rs.next()) {
            any = true;
            System.out.println("\nTicket ID    : " + rs.getInt("ticket_id"));
            System.out.println("Booked By    : " + rs.getString("username"));
            System.out.println("Movie        : " + rs.getString("title"));
            System.out.println("Theatre Type : " + rs.getString("theatre_type"));
            System.out.println("Seats        : " + rs.getString("seat_labels")
                    + " (" + rs.getInt("seats") + ")");
            System.out.printf( "Total Price  : Rs. %.2f%n", rs.getDouble("total_price"));
            System.out.println("Payment Mode : " + rs.getString("payment_mode"));
            System.out.println("Status       : " + rs.getString("status"));
            System.out.println("Booked On    : " + rs.getTimestamp("booking_date"));
            System.out.println("-------------------------------------------");
        }
        if (!any) System.out.println("No bookings found in the system.");
        c.close();
    }

    // -----------------------------------------------------------------
    // 3. Add a new movie
    // -----------------------------------------------------------------
    static void addMovie(Scanner sc) throws Exception {
        if (!ensureAdmin()) return;

        System.out.println("\n========== ADD NEW MOVIE ==========");
        System.out.print("Title    : ");
        String title    = sc.nextLine().trim();
        System.out.print("Language : ");
        String language = sc.nextLine().trim();
        System.out.print("Duration (e.g. 2h 30m) : ");
        String duration = sc.nextLine().trim();

        if (title.isEmpty()) {
            System.out.println("Title cannot be empty. Aborting.");
            return;
        }

        Connection c = DB.getConnection();
        PreparedStatement ps = c.prepareStatement(
                "INSERT INTO movies (title, language, duration) VALUES (?,?,?)");
        ps.setString(1, title);
        ps.setString(2, language);
        ps.setString(3, duration);
        ps.executeUpdate();
        System.out.println("Movie '" + title + "' added successfully.");
        c.close();
    }

    // -----------------------------------------------------------------
    // 4. Add a new theater
    // -----------------------------------------------------------------
    static void addTheater(Scanner sc) throws Exception {
        if (!ensureAdmin()) return;

        System.out.println("\n========== ADD NEW THEATER ==========");
        System.out.print("Theater Name : ");
        String name     = sc.nextLine().trim();
        System.out.print("Location     : ");
        String location = sc.nextLine().trim();

        int year;
        try {
            System.out.print("Started Year : ");
            year = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid year. Aborting.");
            return;
        }

        System.out.print("Movie Types (comma separated, e.g. Bollywood,Hollywood) : ");
        String types = sc.nextLine().trim();

        int seats;
        try {
            System.out.print("Total Seats  : ");
            seats = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid seat count. Aborting.");
            return;
        }

        double rating;
        try {
            System.out.print("Rating (0.0 - 5.0) : ");
            rating = Double.parseDouble(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid rating. Aborting.");
            return;
        }

        if (name.isEmpty()) {
            System.out.println("Theater name cannot be empty. Aborting.");
            return;
        }

        Connection c = DB.getConnection();
        PreparedStatement ps = c.prepareStatement(
                "INSERT INTO theaters (theater_name, location, started_year, movie_types, total_seats, rating) "
                        + "VALUES (?,?,?,?,?,?)");
        ps.setString(1, name);
        ps.setString(2, location);
        ps.setInt(3, year);
        ps.setString(4, types);
        ps.setInt(5, seats);
        ps.setDouble(6, rating);
        ps.executeUpdate();
        System.out.println("Theater '" + name + "' added successfully.");
        c.close();
    }

    // -----------------------------------------------------------------
    // 5. Revenue / sales statistics
    // -----------------------------------------------------------------
    static void viewRevenueStats() throws Exception {
        if (!ensureAdmin()) return;

        Connection c = DB.getConnection();
        Statement  s = c.createStatement();

        ResultSet r1 = s.executeQuery(
                "SELECT COUNT(*) AS cnt, COALESCE(SUM(total_price),0) AS rev "
                        + "FROM tickets WHERE status = 'BOOKED'");
        r1.next();
        int    bookedCnt = r1.getInt("cnt");
        double bookedRev = r1.getDouble("rev");

        ResultSet r2 = s.executeQuery("SELECT COUNT(*) FROM tickets WHERE status = 'CANCELLED'");
        r2.next();
        int cancelledCnt = r2.getInt(1);

        ResultSet r3 = s.executeQuery("SELECT COUNT(*) FROM users WHERE role = 'USER'");
        r3.next();
        int userCnt = r3.getInt(1);

        System.out.println("\n========== REVENUE & STATS ==========");
        System.out.println("Total Registered Users : " + userCnt);
        System.out.println("Active (Booked) Tickets: " + bookedCnt);
        System.out.println("Cancelled Tickets      : " + cancelledCnt);
        System.out.printf( "Total Revenue (Booked) : Rs. %.2f%n", bookedRev);
        System.out.println("=====================================");

        // Top 3 movies by bookings
        ResultSet r4 = s.executeQuery(
                "SELECT m.title, COUNT(t.ticket_id) AS bookings "
                        + "FROM tickets t JOIN movies m ON t.movie_id = m.movie_id "
                        + "WHERE t.status = 'BOOKED' "
                        + "GROUP BY m.title ORDER BY bookings DESC LIMIT 3");
        System.out.println("\nTop Movies by Bookings:");
        boolean any = false;
        while (r4.next()) {
            any = true;
            System.out.printf("  - %-25s : %d booking(s)%n",
                    r4.getString("title"), r4.getInt("bookings"));
        }
        if (!any) System.out.println("  (no bookings yet)");
        c.close();
    }

    // -----------------------------------------------------------------
    // 6. Force-cancel ANY ticket (admin override)
    // -----------------------------------------------------------------
    static void cancelAnyTicket(Scanner sc) throws Exception {
        if (!ensureAdmin()) return;

        System.out.print("\nEnter Ticket ID to force-cancel : ");
        int ticketId;
        try {
            ticketId = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
            return;
        }

        Connection c = DB.getConnection();
        PreparedStatement check = c.prepareStatement(
                "SELECT t.user_id, u.username, t.status "
                        + "FROM tickets t JOIN users u ON t.user_id = u.user_id "
                        + "WHERE t.ticket_id = ?");
        check.setInt(1, ticketId);
        ResultSet rs = check.executeQuery();
        if (!rs.next()) {
            System.out.println("Ticket not found.");
            c.close();
            return;
        }
        String owner = rs.getString("username");
        System.out.println("Ticket belongs to user: " + owner);
        System.out.print("Confirm force-cancel? (yes/no) : ");
        if (!sc.nextLine().trim().equalsIgnoreCase("yes")) {
            System.out.println("Operation aborted.");
            c.close();
            return;
        }

        // Free seats then delete the ticket (mirrors Ticket.cancelTicket flow)
        Theater.freeSeatsByTicketId(ticketId);
        PreparedStatement del = c.prepareStatement("DELETE FROM tickets WHERE ticket_id = ?");
        del.setInt(1, ticketId);
        del.executeUpdate();

        System.out.println("Ticket " + ticketId + " force-cancelled by admin. Seats freed.");
        c.close();
    }
}