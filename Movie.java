package Java_project;

import java.sql.*;

public class Movie {

    static void insertSampleMovies() throws Exception {
        Connection c = DB.getConnection();
        Statement s = c.createStatement();
        ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM movies");
        rs.next();
        if (rs.getInt(1) == 0) {
            s.executeUpdate("INSERT INTO movies (title, language, duration) VALUES ('Pushpa 2', 'Hindi', '3h 20m')");
            s.executeUpdate(
                    "INSERT INTO movies (title, language, duration) VALUES ('KGF Chapter 3', 'Hindi', '2h 55m')");
            s.executeUpdate("INSERT INTO movies (title, language, duration) VALUES ('Fighter', 'Hindi', '2h 30m')");
            s.executeUpdate("INSERT INTO movies (title, language, duration) VALUES ('Pathaan 2', 'Hindi', '2h 45m')");
            s.executeUpdate(
                    "INSERT INTO movies (title, language, duration) VALUES ('Leo Returns', 'English', '2h 50m')");

            s.executeUpdate(
                    "INSERT INTO movies (title, language, duration) VALUES ('Raja Shivaji', 'Marathi', '2h 30m')");
            s.executeUpdate(
                    "INSERT INTO movies (title, language, duration) VALUES ('Pawankhind 2', 'Marathi', '2h 20m')");
            s.executeUpdate(
                    "INSERT INTO movies (title, language, duration) VALUES ('Fatteshikast 2', 'Marathi', '2h 15m')");
            System.out.println("Sample movies loaded.");
        }
        c.close();
    }

    static void showMovies() throws Exception {
        Connection c = DB.getConnection();
        ResultSet rs = c.createStatement().executeQuery("SELECT * FROM movies");
        System.out.println("\nAvailable Movies");
        System.out.println("ID   Title                 Language    Duration");
        System.out.println("--   -----                 --------    --------");
        while (rs.next()) {
            System.out.printf("%-4d %-21s %-11s %-8s%n", rs.getInt("movie_id"), rs.getString("title"),
                    rs.getString("language"), rs.getString("duration"));
        }
        c.close();
    }
}