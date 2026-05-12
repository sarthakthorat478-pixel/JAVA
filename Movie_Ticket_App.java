package Java_project;



import java.util.Scanner;

public class Movie_Ticket_App {

    static Scanner sc = new Scanner(System.in);

    static void printEclipseBanner() {
        System.out.println("\n");
        System.out.println("  ╔══════════════════════════════════════════════════════════════╗");
        System.out.println("  ║                                                              ║");
        System.out.println("  ║        🎬  WELCOME TO ECLIPSE CINEMA  🎬                     ║");
        System.out.println("  ║                                                              ║");
        System.out.println("  ╠══════════════════════════════════════════════════════════════╣");
        System.out.println("  ║                                                              ║");
        System.out.println("  ║   📍 Location     :  Mumbai, Maharashtra                     ║");
        System.out.println("  ║   📅 Established  :  2015                                   ║");
        System.out.println("  ║   🪑 Total Seats  :  110 Premium Seats                      ║");
        System.out.println("  ║   ⭐ Rating       :  4.6 / 5.0  ★★★★★                      ║");
        System.out.println("  ║   🎭 Screens      :  Bollywood | Hollywood | Marathi        ║");
        System.out.println("  ║   🕐 Show Times   :  10:00 AM | 01:30 PM | 05:00 PM | 09:00 PM ║");
        System.out.println("  ║   💺 Seat Types   :  GOLD (Rs.350) | PLATINUM (Rs.550)      ║");
        System.out.println("  ║   📞 Contact      :  +91-22-1234-5678                       ║");
        System.out.println("  ║   🌐 Website      :  www.eclipsecinema.in                   ║");
        System.out.println("  ║                                                              ║");
        System.out.println("  ╠══════════════════════════════════════════════════════════════╣");
        System.out.println("  ║                                                              ║");
        System.out.println("  ║   🏆 Why Choose Eclipse Cinema?                             ║");
        System.out.println("  ║      ✔  State-of-the-art IMAX & Recliner seats              ║");
        System.out.println("  ║      ✔  Dolby Atmos Sound System                            ║");
        System.out.println("  ║      ✔  Easy Online & Counter Booking                       ║");
        System.out.println("  ║      ✔  Premium Food Court inside                           ║");
        System.out.println("  ║      ✔  Free Parking Available                              ║");
        System.out.println("  ║                                                              ║");
        System.out.println("  ╠══════════════════════════════════════════════════════════════╣");
        System.out.println("  ║                                                              ║");
        System.out.println("  ║        🎟  Book Your Tickets Now & Enjoy The Show!          ║");
        System.out.println("  ║                                                              ║");
        System.out.println("  ╚══════════════════════════════════════════════════════════════╝");
        System.out.println("\n");
    }

    // ----------------- USER MENU (existing flow, untouched logic) -----------------
    static void userMenu() throws Exception {
        while (true) {
            System.out.println("\n========== USER DASHBOARD ==========");
            System.out.println("Logged in as : " + User.loggedInUsername + "  [USER]");
            System.out.println("====================================");
            System.out.println("1. Book Ticket");
            System.out.println("2. My Tickets");
            System.out.println("3. Cancel Ticket");
            System.out.println("4. View Theaters");
            System.out.println("5. Logout");
            System.out.print("Enter your choice : ");
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    Ticket.bookTicket(sc);
                    break;
                case "2":
                    Ticket.myTickets();
                    break;
                case "3":
                    Ticket.cancelTicket(sc);
                    break;
                case "4":
                    Theater.showTheaters();
                    break;
                case "5":
                    User.logout();
                    System.out.println("Logged out.");
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    // ----------------- ADMIN MENU (new) -----------------
    static void adminMenu() throws Exception {
        while (true) {
            System.out.println("\n========== ADMIN DASHBOARD ==========");
            System.out.println("Logged in as : " + User.loggedInUsername + "  [ADMIN]");
            System.out.println("=====================================");
            System.out.println("1. View All Users");
            System.out.println("2. View All Bookings");
            System.out.println("3. Add New Movie");
            System.out.println("4. Add New Theater");
            System.out.println("5. View Revenue & Stats");
            System.out.println("6. Force-Cancel a Ticket");
            System.out.println("7. View Movies (catalog)");
            System.out.println("8. View Theaters (catalog)");
            System.out.println("9. Logout");
            System.out.print("Enter your choice : ");
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    Admin.viewAllUsers();
                    break;
                case "2":
                    Admin.viewAllBookings();
                    break;
                case "3":
                    Admin.addMovie(sc);
                    break;
                case "4":
                    Admin.addTheater(sc);
                    break;
                case "5":
                    Admin.viewRevenueStats();
                    break;
                case "6":
                    Admin.cancelAnyTicket(sc);
                    break;
                case "7":
                    Movie.showMovies();
                    break;
                case "8":
                    Theater.showTheaters();
                    break;
                case "9":
                    User.logout();
                    System.out.println("Logged out.");
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    /** Route to the correct dashboard based on the logged-in role. */
    static void routeAfterLogin() throws Exception {
        if (User.isAdmin()) {
            adminMenu();
        } else {
            userMenu();
        }
    }

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            DB.createDatabase();
            DB.createTables();
            DB.alterTableIfNeeded();
            Movie.insertSampleMovies();
            Theater.insertSampleTheaters();

            // Print Eclipse Cinema banner FIRST
            printEclipseBanner();

            while (true) {
                System.out.println("  ══════════════════════════════════════");
                System.out.println("           MOVIE TICKET GENERATOR        ");
                System.out.println("  ══════════════════════════════════════");
                System.out.println("  1. Register");
                System.out.println("  2. Login");
                System.out.println("  3. Exit");
                System.out.println("  ══════════════════════════════════════");
                System.out.print("  Enter your choice : ");
                String choice = sc.nextLine().trim();
                switch (choice) {
                    case "1":
                        User.register(sc);
                        break;
                    case "2":
                        if (User.login(sc))
                            routeAfterLogin();
                        break;
                    case "3":
                        System.out.println("\n  Thank you for visiting Eclipse Cinema!");
                        System.out.println("  See you again! 🎬");
                        System.exit(0);
                        break;
                    default:
                        System.out.println("  Invalid option. Enter 1, 2 or 3.");
                }
            }
        } catch (Exception e) {
            System.out.println("Something went wrong: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
