package Java_project;

import java.sql.*;

public class DB {

    static final String ROOT_URL = "jdbc:mysql://localhost:3306/";
    static final String DB_URL = "jdbc:mysql://localhost:3306/movie_ticket_db";
    static final String DB_USER = "root";
    static final String DB_PASS = "root";
    static final double GST_RATE = 0.18;

    static Connection getConnection() throws Exception {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    static void createDatabase() throws Exception {
        Connection c = DriverManager.getConnection(ROOT_URL, DB_USER, DB_PASS);
        c.createStatement().executeUpdate("CREATE DATABASE IF NOT EXISTS movie_ticket_db");
        System.out.println("Database is ready.");
        c.close();
    }

    static void createTables() throws Exception {
        Connection c = getConnection();
        Statement s = c.createStatement();


        s.executeUpdate("CREATE TABLE IF NOT EXISTS users (" + "user_id  INT AUTO_INCREMENT PRIMARY KEY,"
                + "username VARCHAR(50) UNIQUE NOT NULL," + "password VARCHAR(50) NOT NULL,"
                + "email    VARCHAR(100),"
                + "role     VARCHAR(10) NOT NULL DEFAULT 'USER')");


        s.executeUpdate("CREATE TABLE IF NOT EXISTS movies (" + "movie_id INT AUTO_INCREMENT PRIMARY KEY,"
                + "title    VARCHAR(100) NOT NULL," + "language VARCHAR(30)," + "duration VARCHAR(20))");


        s.executeUpdate("CREATE TABLE IF NOT EXISTS theaters (" + "theater_id    INT AUTO_INCREMENT PRIMARY KEY,"
                + "theater_name  VARCHAR(100) NOT NULL," + "location      VARCHAR(150)," + "started_year  INT,"
                + "movie_types   VARCHAR(200)," + "total_seats   INT DEFAULT 100," + "rating        DECIMAL(2,1))");


        s.executeUpdate("CREATE TABLE IF NOT EXISTS shows (" + "show_id     INT AUTO_INCREMENT PRIMARY KEY,"
                + "movie_id    INT NOT NULL," + "theater_id  INT NOT NULL," + "show_date   VARCHAR(12) NOT NULL,"
                + "show_time   VARCHAR(10) NOT NULL," + "FOREIGN KEY (movie_id)  REFERENCES movies(movie_id),"
                + "FOREIGN KEY (theater_id) REFERENCES theaters(theater_id))");


        s.executeUpdate("CREATE TABLE IF NOT EXISTS booked_seats (" + "id         INT AUTO_INCREMENT PRIMARY KEY,"
                + "show_id    INT NOT NULL," + "seat_label VARCHAR(10) NOT NULL," + "ticket_id  INT,"
                + "UNIQUE KEY uniq_seat (show_id, seat_label)," + "FOREIGN KEY (show_id) REFERENCES shows(show_id))");


        s.executeUpdate("CREATE TABLE IF NOT EXISTS tickets (" + "ticket_id      INT AUTO_INCREMENT PRIMARY KEY,"
                + "user_id        INT NOT NULL," + "movie_id       INT NOT NULL," + "show_id        INT,"
                + "theatre_type   VARCHAR(30)," + "seats          INT NOT NULL," + "seat_labels    VARCHAR(200),"
                + "base_price     DOUBLE NOT NULL," + "gst_amount     DOUBLE NOT NULL,"
                + "total_price    DOUBLE NOT NULL," + "payment_mode   VARCHAR(30) DEFAULT 'PENDING',"
                + "payment_detail VARCHAR(100)," + "status         VARCHAR(20) DEFAULT 'BOOKED',"
                + "booking_date   TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

        System.out.println("All tables are ready.");
        c.close();
    }

    static void alterTableIfNeeded() throws Exception {
        Connection c = getConnection();
        Statement s = c.createStatement();
        try {
            s.executeUpdate("ALTER TABLE tickets ADD COLUMN payment_mode   VARCHAR(30) DEFAULT 'PENDING'");
        } catch (SQLException ignored) {
        }
        try {
            s.executeUpdate("ALTER TABLE tickets ADD COLUMN payment_detail VARCHAR(100)");
        } catch (SQLException ignored) {
        }
        try {
            s.executeUpdate("ALTER TABLE tickets ADD COLUMN show_id        INT");
        } catch (SQLException ignored) {
        }
        try {
            s.executeUpdate("ALTER TABLE tickets ADD COLUMN seat_labels    VARCHAR(200)");
        } catch (SQLException ignored) {
        }
        // Add role column to users table for older databases (safe if already exists)
        try {
            s.executeUpdate("ALTER TABLE users ADD COLUMN role VARCHAR(10) NOT NULL DEFAULT 'USER'");
        } catch (SQLException ignored) {
        }

        // Seed a default admin account if no admin exists yet
        try {
            ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'");
            rs.next();
            if (rs.getInt(1) == 0) {
                s.executeUpdate(
                        "INSERT INTO users (username, password, email, role) "
                                + "VALUES ('admin', 'admin123', 'admin@eclipsecinema.in', 'ADMIN')");
                System.out.println("Default admin created -> username: admin | password: admin123");
            }
        } catch (SQLException ignored) {
        }
        c.close();
    }

    public static void dropDatabase() {

    }
}