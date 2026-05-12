package Java_project;

import java.sql.*;
import java.util.Scanner;

public class User {

    static int    loggedInUserId   = -1;
    static String loggedInUsername = "";
    static String loggedInRole     = "";   // "USER" or "ADMIN" once logged in

    static void register(Scanner sc) throws Exception {
        System.out.println("\nREGISTER (New User)");
        System.out.print("Enter username : ");
        String username = sc.nextLine().trim();
        System.out.print("Enter password : ");
        String password = sc.nextLine().trim();
        System.out.print("Enter email    : ");
        String email = sc.nextLine().trim();

        Connection c = DB.getConnection();
        // Self-registration is always for the USER role; admin accounts are
        // pre-seeded by the system and cannot be created from this screen.
        PreparedStatement ps = c.prepareStatement(
                "INSERT INTO users (username, password, email, role) VALUES (?, ?, ?, 'USER')");
        ps.setString(1, username);
        ps.setString(2, password);
        ps.setString(3, email);
        try {
            ps.executeUpdate();
            System.out.println("Registration successful as USER. Please login now.");
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Username already exists. Please try a different one.");
        }
        c.close();
    }

    static boolean login(Scanner sc) throws Exception {
        System.out.println("\nLOGIN");
        System.out.print("Username : ");
        String username = sc.nextLine().trim();
        System.out.print("Password : ");
        String password = sc.nextLine().trim();

        // Basic validation: empty username/password is rejected before hitting DB
        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("Username and password cannot be empty.");
            return false;
        }

        Connection c = DB.getConnection();
        PreparedStatement ps = c.prepareStatement(
                "SELECT user_id, username, role FROM users WHERE username=? AND password=?");
        ps.setString(1, username);
        ps.setString(2, password);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            loggedInUserId   = rs.getInt("user_id");
            loggedInUsername = rs.getString("username");
            String role      = rs.getString("role");
            // Defensive: legacy rows could have NULL role; treat them as USER
            loggedInRole     = (role == null || role.trim().isEmpty()) ? "USER" : role.toUpperCase();

            if ("ADMIN".equals(loggedInRole)) {
                System.out.println("Welcome, " + loggedInUsername + "! [ADMIN ACCESS GRANTED]");
            } else {
                System.out.println("Welcome, " + loggedInUsername + "! [USER ACCESS GRANTED]");
            }
            c.close();
            return true;
        }
        System.out.println("Invalid credentials. If you are new, please register first.");
        c.close();
        return false;
    }

    /** Resets all session fields on logout. Called from the menu loops. */
    static void logout() {
        loggedInUserId   = -1;
        loggedInUsername = "";
        loggedInRole     = "";
    }

    static boolean isAdmin() {
        return "ADMIN".equals(loggedInRole);
    }
}


