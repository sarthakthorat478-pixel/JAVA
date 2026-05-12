package Java_project;

import java.sql.*;
import java.util.List;

public class Theater {


    private static final java.util.Set<String> PRE_RESERVED_SEATS = new java.util.HashSet<>(
            java.util.Arrays.asList("A1", "A2", "A3",
                    "E6", "E7",
                    "J10", "J11", "J12"
            ));

    static void insertSampleTheaters() throws Exception {
        Connection c = DB.getConnection();
        Statement s = c.createStatement();

        ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM theaters");
        rs.next();
        if (rs.getInt(1) == 0) {

            s.executeUpdate(
                    "INSERT INTO theaters (theater_name, location, started_year, movie_types, total_seats, rating) VALUES "
                            + "('Eclipse Theatre',  'Mumbai, Maharashtra', 2015, 'Bollywood,Hollywood,Marathi',          110, 4.6)");
            s.executeUpdate(
                    "INSERT INTO theaters (theater_name, location, started_year, movie_types, total_seats, rating) VALUES "
                            + "('PVR Cinemas',      'Mumbai, Maharashtra', 1997, 'Bollywood,Hollywood,South Indian',     120, 4.5)");
            s.executeUpdate(
                    "INSERT INTO theaters (theater_name, location, started_year, movie_types, total_seats, rating) VALUES "
                            + "('INOX Multiplex',   'Mumbai, Maharashtra', 2002, 'Bollywood,Hollywood,Hindi,English',    100, 4.3)");
            s.executeUpdate(
                    "INSERT INTO theaters (theater_name, location, started_year, movie_types, total_seats, rating) VALUES "
                            + "('Cinepolis',        'Mumbai, Maharashtra', 2009, 'Hollywood,Bollywood,Hindi',             90, 4.2)");
            s.executeUpdate(
                    "INSERT INTO theaters (theater_name, location, started_year, movie_types, total_seats, rating) VALUES "
                            + "('Miraj Cinemas',    'Mumbai, Maharashtra', 2012, 'Bollywood,Marathi,South Indian',        80, 4.0)");
            s.executeUpdate(
                    "INSERT INTO theaters (theater_name, location, started_year, movie_types, total_seats, rating) VALUES "
                            + "('Carnival Cinemas', 'Mumbai, Maharashtra', 2010, 'Bollywood,Hollywood,Regional',         100, 3.8)");
            System.out.println("Sample theaters loaded.");
        }


        ResultSet rs2 = s.executeQuery("SELECT COUNT(*) FROM shows");
        rs2.next();
        if (rs2.getInt(1) == 0) {
            insertSampleShows(c);
        }
        c.close();
    }

    private static void insertSampleShows(Connection c) throws Exception {
        String[] times = { "10:00 AM", "01:30 PM", "05:00 PM", "09:00 PM" };
        String[] dates = getNextDates(7);


        ResultSet rmv = c.createStatement().executeQuery("SELECT COUNT(*) FROM movies");
        rmv.next();
        int totalMovies = rmv.getInt(1);

        ResultSet rth = c.createStatement().executeQuery("SELECT COUNT(*) FROM theaters");
        rth.next();
        int totalTheaters = rth.getInt(1);

        PreparedStatement ps = c
                .prepareStatement("INSERT INTO shows (movie_id, theater_id, show_date, show_time) VALUES (?,?,?,?)");

        for (String date : dates) {
            for (int movieId = 1; movieId <= totalMovies; movieId++) {
                for (int theaterId = 1; theaterId <= totalTheaters; theaterId++) {
                    for (String time : times) {
                        ps.setInt(1, movieId);
                        ps.setInt(2, theaterId);
                        ps.setString(3, date);
                        ps.setString(4, time);
                        ps.executeUpdate();
                    }
                }
            }
        }
        System.out.println("Sample shows loaded.");
    }

    static String[] getNextDates(int count) {
        String[] dates = new String[count];
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
        for (int i = 0; i < count; i++) {
            dates[i] = today.plusDays(i).format(fmt);
        }
        return dates;
    }

    static void showTheaters() throws Exception {
        Connection c = DB.getConnection();
        ResultSet rs = c.createStatement().executeQuery("SELECT * FROM theaters ORDER BY theater_id");

        System.out.println("\n+----+----------------------+---------------------+-------+-------+---------+");
        System.out.println("| ID | Theater Name         | Location            | Since | Seats | Rating  |");
        System.out.println("+----+----------------------+---------------------+-------+-------+---------+");

        while (rs.next()) {
            System.out.printf("| %-2d | %-20s | %-19s | %-5d | %-5d | %.1f %-3s |%n", rs.getInt("theater_id"),
                    rs.getString("theater_name"), rs.getString("location"), rs.getInt("started_year"),
                    rs.getInt("total_seats"), rs.getDouble("rating"), "***");
            System.out.printf("|    | Screens : %-61s |%n", rs.getString("movie_types"));
            System.out.println("+----+----------------------+---------------------+-------+-------+---------+");
        }
        c.close();
    }

    static boolean showAvailableShows(int movieId, String date) throws Exception {
        Connection c = DB.getConnection();
        PreparedStatement ps = c.prepareStatement("SELECT s.show_id, t.theater_name, t.location, t.rating, "
                + "s.show_time, t.total_seats " + "FROM shows s JOIN theaters t ON s.theater_id = t.theater_id "
                + "WHERE s.movie_id = ? AND s.show_date = ? " + "AND t.location LIKE '%Mumbai%' "
                + "ORDER BY t.theater_id, s.show_time");
        ps.setInt(1, movieId);
        ps.setString(2, date);
        ResultSet rs = ps.executeQuery();

        System.out.println("\nAvailable Shows on " + date + " :");
        System.out
                .println("+---------+----------------------+---------------------+------------+--------+------------+");
        System.out
                .println("| Show ID | Theater              | Location            | Time       | Rating | Seats Left |");
        System.out
                .println("+---------+----------------------+---------------------+------------+--------+------------+");

        boolean found = false;
        while (rs.next()) {
            int showId = rs.getInt("show_id");
            int totalSeats = rs.getInt("total_seats");
            int booked = getBookedSeatCount(showId);
            int available = totalSeats - booked;

            System.out.printf("| %-7d | %-20s | %-19s | %-10s | %-6.1f | %-10d |%n", showId,
                    rs.getString("theater_name"), rs.getString("location"), rs.getString("show_time"),
                    rs.getDouble("rating"), available);
            found = true;
        }
        System.out
                .println("+---------+----------------------+---------------------+------------+--------+------------+");
        if (!found) {
            System.out.println("  No shows available for this movie on " + date + ".");
        }
        c.close();
        return found;
    }

    static int getBookedSeatCount(int showId) throws Exception {
        Connection c = DB.getConnection();
        PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM booked_seats bs "
                + "JOIN tickets t ON bs.ticket_id = t.ticket_id " + "WHERE bs.show_id = ? AND t.status = 'BOOKED'");
        ps.setInt(1, showId);
        ResultSet rs = ps.executeQuery();
        int count = 0;
        if (rs.next())
            count = rs.getInt(1);
        c.close();
        return count;
    }

    static void displaySeatMap(int showId) throws Exception {
        Connection c = DB.getConnection();
        PreparedStatement ps = c.prepareStatement("SELECT bs.seat_label FROM booked_seats bs "
                + "JOIN tickets t ON bs.ticket_id = t.ticket_id " + "WHERE bs.show_id = ? AND t.status = 'BOOKED'");
        ps.setInt(1, showId);
        ResultSet rs = ps.executeQuery();

        java.util.Set<String> booked = new java.util.HashSet<>();
        while (rs.next())
            booked.add(rs.getString("seat_label"));
        c.close();

        System.out.println("\n  +------ SEAT MAP (Show ID: " + showId + ") ------+");
        System.out.println("  |       ** SCREEN THIS SIDE **          |");
        System.out.println("  +---------------------------------------+");
        System.out.print("  |     ");
        for (int col = 1; col <= 12; col++)
            System.out.printf("%3d", col);
        System.out.println("  |");
        System.out.println("  +---------------------------------------+");

        char[] rows = { 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J' };
        for (char row : rows) {
            System.out.printf("  |  %c  ", row);
            for (int col = 1; col <= 12; col++) {
                String label = String.valueOf(row) + col;
                if (PRE_RESERVED_SEATS.contains(label)) {
                    System.out.print(" RR");
                } else if (booked.contains(label)) {
                    System.out.print(" XX");
                } else {
                    System.out.print(" []");
                }
            }
            System.out.println("  |");
        }
        System.out.println("  +---------------------------------------+");
        System.out.println("  |  [] = Available  XX = Booked  RR = Reserved  |");
        System.out.println("  |  Rows: A to J,  Columns: 1 to 12     |");
        System.out.println("  |  Seat format example: A1, B5, J12    |");
        System.out.println("  +---------------------------------------+");
    }

    static boolean isSeatBooked(int showId, String seatLabel) throws Exception {
        Connection c = DB.getConnection();
        PreparedStatement ps = c
                .prepareStatement("SELECT bs.id FROM booked_seats bs " + "JOIN tickets t ON bs.ticket_id = t.ticket_id "
                        + "WHERE bs.show_id = ? AND bs.seat_label = ? AND t.status = 'BOOKED'");
        ps.setInt(1, showId);
        ps.setString(2, seatLabel.toUpperCase());
        ResultSet rs = ps.executeQuery();
        boolean result = rs.next();
        c.close();
        return result;
    }

    static boolean isPreReservedSeat(String seatLabel) {
        return PRE_RESERVED_SEATS.contains(seatLabel.toUpperCase());
    }

    static boolean isValidSeatLabel(String label) {
        if (label == null || label.length() < 2 || label.length() > 3)
            return false;
        char row = Character.toUpperCase(label.charAt(0));
        if (row < 'A' || row > 'J')
            return false;
        try {
            int col = Integer.parseInt(label.substring(1));
            return col >= 1 && col <= 12;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    static void registerBookedSeats(int showId, List<String> seatLabels, int ticketId) throws Exception {
        Connection c = DB.getConnection();
        PreparedStatement ps = c
                .prepareStatement("INSERT INTO booked_seats (show_id, seat_label, ticket_id) VALUES (?,?,?)");
        for (String label : seatLabels) {
            ps.setInt(1, showId);
            ps.setString(2, label.toUpperCase());
            ps.setInt(3, ticketId);
            ps.executeUpdate();
        }
        c.close();
    }

    static void freeSeatsByTicketId(int ticketId) throws Exception {
        Connection c = DB.getConnection();
        PreparedStatement ps = c.prepareStatement("DELETE FROM booked_seats WHERE ticket_id = ?");
        ps.setInt(1, ticketId);
        ps.executeUpdate();
        c.close();
    }

    static String getShowSummary(int showId) throws Exception {
        Connection c = DB.getConnection();
        PreparedStatement ps = c.prepareStatement("SELECT t.theater_name, s.show_date, s.show_time "
                + "FROM shows s JOIN theaters t ON s.theater_id = t.theater_id " + "WHERE s.show_id = ?");
        ps.setInt(1, showId);
        ResultSet rs = ps.executeQuery();
        String summary = "N/A";
        if (rs.next()) {
            summary = rs.getString("theater_name") + " | " + rs.getString("show_date") + " | "
                    + rs.getString("show_time");
        }
        c.close();
        return summary;
    }

    static int[] validateShow(int showId, int movieId, String date) throws Exception {
        Connection c = DB.getConnection();
        PreparedStatement ps = c.prepareStatement("SELECT t.theater_id, t.total_seats, t.theater_name "
                + "FROM shows s JOIN theaters t ON s.theater_id = t.theater_id "
                + "WHERE s.show_id = ? AND s.movie_id = ? AND s.show_date = ?");
        ps.setInt(1, showId);
        ps.setInt(2, movieId);
        ps.setString(3, date);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            int[] result = { rs.getInt("theater_id"), rs.getInt("total_seats") };
            c.close();
            return result;
        }
        c.close();
        return null;
    }

    static String getTheaterNameByShow(int showId) throws Exception {
        Connection c = DB.getConnection();
        PreparedStatement ps = c.prepareStatement("SELECT t.theater_name FROM shows s "
                + "JOIN theaters t ON s.theater_id = t.theater_id " + "WHERE s.show_id = ?");
        ps.setInt(1, showId);
        ResultSet rs = ps.executeQuery();
        String name = "N/A";
        if (rs.next())
            name = rs.getString("theater_name");
        c.close();
        return name;
    }
}
