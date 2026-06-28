import java.util.*;

// ─────────────────────────────────────────────
//  DATA MODELS
// ─────────────────────────────────────────────

class User {
    String userId;
    String password;
    String name;

    User(String userId, String password, String name) {
        this.userId = userId;
        this.password = password;
        this.name = name;
    }
}

class Ticket {
    String pnr;
    String userId;
    String trainNumber;
    String trainName;
    String classType;
    String journeyDate;
    String from;
    String to;
    String passengerName;

    Ticket(String pnr, String userId, String trainNumber, String trainName,
           String classType, String journeyDate, String from, String to, String passengerName) {
        this.pnr = pnr;
        this.userId = userId;
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.classType = classType;
        this.journeyDate = journeyDate;
        this.from = from;
        this.to = to;
        this.passengerName = passengerName;
    }

    @Override
    public String toString() {
        return "\n╔══════════════════════════════════════════╗" +
               "\n  TICKET DETAILS" +
               "\n╠══════════════════════════════════════════╣" +
               "\n  PNR Number    : " + pnr +
               "\n  Passenger     : " + passengerName +
               "\n  Train Number  : " + trainNumber +
               "\n  Train Name    : " + trainName +
               "\n  Class         : " + classType +
               "\n  Date          : " + journeyDate +
               "\n  From          : " + from +
               "\n  To            : " + to +
               "\n╚══════════════════════════════════════════╝";
    }
}

// ─────────────────────────────────────────────
//  DATABASE (In-Memory)
// ─────────────────────────────────────────────

class Database {
    // Pre-loaded users
    static Map<String, User> users = new HashMap<>();
    // PNR → Ticket
    static Map<String, Ticket> tickets = new HashMap<>();
    // Train Number → Train Name
    static Map<String, String> trains = new LinkedHashMap<>();

    static {
        users.put("admin", new User("admin", "admin123", "Admin User"));
        users.put("surya", new User("surya", "pass123", "Surya"));
        users.put("rahul", new User("rahul", "rahul456", "Rahul Sharma"));

        trains.put("12301", "Rajdhani Express");
        trains.put("12302", "Shatabdi Express");
        trains.put("12951", "Mumbai Rajdhani");
        trains.put("22691", "Rajdhani Express (South)");
        trains.put("15011", "Lucknow Mail");
    }

    static int pnrCounter = 100001;

    static String generatePNR() {
        return "PNR" + (pnrCounter++);
    }
}

// ─────────────────────────────────────────────
//  MODULES
// ─────────────────────────────────────────────

class LoginModule {
    static User loggedInUser = null;

    static boolean login(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("           LOGIN TO RESERVATION SYSTEM      ");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.print("  Enter User ID   : ");
        String userId = sc.nextLine().trim();
        System.out.print("  Enter Password  : ");
        String password = sc.nextLine().trim();

        User user = Database.users.get(userId);
        if (user != null && user.password.equals(password)) {
            loggedInUser = user;
            System.out.println("\n  ✔ Login successful! Welcome, " + user.name + ".");
            return true;
        } else {
            System.out.println("\n  ✘ Invalid credentials. Please try again.");
            return false;
        }
    }

    static void logout() {
        System.out.println("\n  Logged out successfully. Goodbye, " + loggedInUser.name + "!");
        loggedInUser = null;
    }
}

class ReservationModule {
    static void reserve(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("           TRAIN RESERVATION FORM           ");
        System.out.println("╚══════════════════════════════════════════╝");

        System.out.println("\n  Available Trains:");
        System.out.println("  ─────────────────────────────────────");
        for (Map.Entry<String, String> entry : Database.trains.entrySet()) {
            System.out.printf("  %-8s → %s%n", entry.getKey(), entry.getValue());
        }
        System.out.println("  ─────────────────────────────────────");

        System.out.print("\n  Enter Train Number  : ");
        String trainNo = sc.nextLine().trim();

        String trainName = Database.trains.get(trainNo);
        if (trainName == null) {
            System.out.println("  ✘ Train not found. Reservation cancelled.");
            return;
        }
        System.out.println("  Train Name          : " + trainName + "  [auto-filled]");

        System.out.println("\n  Class Types: 1A | 2A | 3A | SL | CC | GN");
        System.out.print("  Select Class        : ");
        String classType = sc.nextLine().trim().toUpperCase();

        System.out.print("  Journey Date (DD/MM/YYYY): ");
        String date = sc.nextLine().trim();

        System.out.print("  From (Station)      : ");
        String from = sc.nextLine().trim();

        System.out.print("  To   (Station)      : ");
        String to = sc.nextLine().trim();

        System.out.print("  Passenger Name      : ");
        String passengerName = sc.nextLine().trim();

        String pnr = Database.generatePNR();
        Ticket ticket = new Ticket(pnr, LoginModule.loggedInUser.userId,
                trainNo, trainName, classType, date, from, to, passengerName);
        Database.tickets.put(pnr, ticket);

        System.out.println("\n  ✔ Reservation Successful!");
        System.out.println(ticket);
        System.out.println("\n  [Please note your PNR: " + pnr + "]");
    }
}

class CancellationModule {
    static void cancel(Scanner sc) {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("           TICKET CANCELLATION FORM         ");
        System.out.println("╚══════════════════════════════════════════╝");

        System.out.print("\n  Enter PNR Number : ");
        String pnr = sc.nextLine().trim().toUpperCase();

        Ticket ticket = Database.tickets.get(pnr);
        if (ticket == null) {
            System.out.println("  ✘ No ticket found for PNR: " + pnr);
            return;
        }

        // Only allow cancellation of own tickets (unless admin)
        if (!ticket.userId.equals(LoginModule.loggedInUser.userId)
                && !LoginModule.loggedInUser.userId.equals("admin")) {
            System.out.println("  ✘ Access denied. You can only cancel your own tickets.");
            return;
        }

        System.out.println(ticket);
        System.out.print("\n  Confirm cancellation? Press OK to confirm (yes/no): ");
        String confirm = sc.nextLine().trim().toLowerCase();

        if (confirm.equals("yes") || confirm.equals("ok") || confirm.equals("y")) {
            Database.tickets.remove(pnr);
            System.out.println("\n  ✔ Ticket with PNR " + pnr + " has been successfully cancelled.");
        } else {
            System.out.println("\n  Cancellation aborted. Your ticket is still active.");
        }
    }
}

class ViewTicketsModule {
    static void viewMyTickets() {
        String uid = LoginModule.loggedInUser.userId;
        boolean found = false;
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("           YOUR BOOKED TICKETS              ");
        System.out.println("╚══════════════════════════════════════════╝");
        for (Ticket t : Database.tickets.values()) {
            if (t.userId.equals(uid)) {
                System.out.println(t);
                found = true;
            }
        }
        if (!found) System.out.println("  No tickets found for your account.");
    }
}

// ─────────────────────────────────────────────
//  MAIN APPLICATION
// ─────────────────────────────────────────────

public class OnlineReservationSystem {

    static void printBanner() {
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║       ONLINE RAILWAY RESERVATION SYSTEM          ║");
        System.out.println("║  Save time · Book anytime · Travel anywhere      ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
    }

    static void printMainMenu() {
        System.out.println("\n┌─────────────────────────────┐");
        System.out.println("│         MAIN MENU           │");
        System.out.println("├─────────────────────────────┤");
        System.out.println("│  1. Reserve a Ticket        │");
        System.out.println("│  2. Cancel a Ticket         │");
        System.out.println("│  3. View My Tickets         │");
        System.out.println("│  4. Logout                  │");
        System.out.println("└─────────────────────────────┘");
        System.out.print("  Choose option: ");
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        printBanner();

        // ── Login Loop ──
        boolean loggedIn = false;
        int attempts = 0;
        while (!loggedIn && attempts < 3) {
            loggedIn = LoginModule.login(sc);
            if (!loggedIn) attempts++;
        }
        if (!loggedIn) {
            System.out.println("\n  ✘ Too many failed attempts. Exiting.");
            sc.close();
            return;
        }

        // ── Main Menu Loop ──
        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    ReservationModule.reserve(sc);
                    break;
                case "2":
                    CancellationModule.cancel(sc);
                    break;
                case "3":
                    ViewTicketsModule.viewMyTickets();
                    break;
                case "4":
                    LoginModule.logout();
                    running = false;
                    break;
                default:
                    System.out.println("  ✘ Invalid option. Please enter 1-4.");
            }
        }

        sc.close();
        System.out.println("\n  Thank you for using the Online Reservation System!");
    }
}
