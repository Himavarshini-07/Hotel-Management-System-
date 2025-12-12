import java.io.*;
import java.util.*;

class User {
    String username, password, role;  // visitor or staff

    User(String u, String p, String r) {
        username = u;
        password = p;
        role = r;
    }
}

class Room {
    int roomNo;
    boolean booked;
    String bookedBy;
    Room(int no) {
        roomNo = no;
        booked = false;
        bookedBy = "None";
    }
}

public class HotelManagement11 {

    static Scanner sc = new Scanner(System.in);
    static ArrayList<User> users = new ArrayList<>();
    static ArrayList<Room> rooms = new ArrayList<>();

    public static void main(String[] args) {

        // Default staff account
        users.add(new User("admin", "admin123", "staff"));

        // Creating 10 rooms
        for (int i = 1; i <= 10; i++) {
            rooms.add(new Room(i));
        }

        while (true) {
            System.out.println("\n===== HOTEL MANAGEMENT SYSTEM =====");
            System.out.println("1. Sign Up");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose: ");
            int ch = sc.nextInt();

            switch (ch) {
                case 1 -> signup();
                case 2 -> login();
                case 3 -> System.exit(0);
                default -> System.out.println("Invalid Option!");
            }
        }
    }

    // SIGNUP
    static void signup() {
        System.out.print("Enter username: ");
        String u = sc.next();

        System.out.print("Enter password: ");
        String p = sc.next();

        System.out.print("Role (visitor/staff): ");
        String r = sc.next().toLowerCase();

        if (!r.equals("visitor") && !r.equals("staff")) {
            System.out.println("Invalid role! Use ONLY visitor or staff.");
            return;
        }

        users.add(new User(u, p, r));
        System.out.println("Account Created Successfully!");
    }

    // LOGIN
    static void login() {
        System.out.print("Username: ");
        String u = sc.next();

        System.out.print("Password: ");
        String p = sc.next();

        for (User user : users) {
            if (user.username.equals(u) && user.password.equals(p)) {
                System.out.println("Login Successful!");

                if (user.role.equals("visitor"))
                    visitorMenu(user.username);
                else
                    staffMenu();

                return;
            }
        }
        System.out.println("Invalid Username or Password!");
    }

    // VISITOR MENU
    static void visitorMenu(String username) {
        while (true) {
            System.out.println("\n--- VISITOR MENU ---");
            System.out.println("1. View Available Rooms");
            System.out.println("2. Book Room");
            System.out.println("3. Make Payment");
            System.out.println("4. View Bill");
            System.out.println("5. Export Bill");
            System.out.println("6. Logout");
            System.out.print("Choose: ");
            int ch = sc.nextInt();

            switch (ch) {
                case 1 -> viewAvailableRooms();
                case 2 -> bookRoom(username);
                case 3 -> makePayment(username);
                case 4 -> generateBill(username);
                case 5 -> exportBill(username);
                case 6 -> { return; }
                default -> System.out.println("Invalid Option!");
            }
        }
    }

    // STAFF MENU
    static void staffMenu() {
        while (true) {
            System.out.println("\n--- STAFF MENU ---");
            System.out.println("1. View All Rooms");
            System.out.println("2. Generate Customer Bill");
            System.out.println("3. Export Customer Bill");
            System.out.println("4. Logout");
            System.out.print("Choose: ");
            int ch = sc.nextInt();

            switch (ch) {
                case 1 -> viewAllRooms();
                case 2 -> {
                    System.out.print("Enter Customer Name: ");
                    String name = sc.next();
                    generateBill(name);
                }
                case 3 -> {
                    System.out.print("Enter Customer Name: ");
                    String name = sc.next();
                    exportBill(name);
                }
                case 4 -> { return; }
                default -> System.out.println("Invalid Option!");
            }
        }
    }

    // ROOM FUNCTIONS
    static void viewAvailableRooms() {
        System.out.println("\nAvailable Rooms:");
        for (Room r : rooms) {
            if (!r.booked)
                System.out.println("Room " + r.roomNo);
        }
    }

    static void viewAllRooms() {
        System.out.println("\nRoom Status:");
        for (Room r : rooms) {
            System.out.println("Room " + r.roomNo +
                               " | Booked: " + r.booked +
                               " | By: " + r.bookedBy);
        }
    }

    static void bookRoom(String username) {
        System.out.print("Enter room number: ");
        int num = sc.nextInt();

        for (Room r : rooms) {
            if (r.roomNo == num) {
                if (r.booked) {
                    System.out.println("Room Already Booked!");
                } else {
                    r.booked = true;
                    r.bookedBy = username;
                    System.out.println("Room Booked Successfully!");
                }
                return;
            }
        }
        System.out.println("Invalid Room Number!");
    }

    // PAYMENT
    static void makePayment(String username) {
        int amount = calculateBill(username);

        if (amount == 0) {
            System.out.println("You have no bookings!");
            return;
        }

        System.out.println("Your total bill is: ₹" + amount);
        System.out.print("Enter Amount to Pay: ₹");
        int pay = sc.nextInt();

        if (pay == amount) {
            System.out.println("Payment Successful!");
        } else {
            System.out.println("Incorrect Amount! Payment Failed!");
        }
    }

    // BILLING
    static int calculateBill(String username) {
        int count = 0;
        for (Room r : rooms) {
            if (r.bookedBy.equals(username))
                count++;
        }
        return count * 1500;
    }

    static void generateBill(String username) {
        int total = calculateBill(username);

        if (total == 0) {
            System.out.println("No Bookings Found for " + username);
            return;
        }

        System.out.println("\n------ BILL ------");
        System.out.println("Customer: " + username);
        System.out.println("Amount: ₹" + total);
        System.out.println("------------------");
    }

    // EXPORT BILL TO FILE
    static void exportBill(String username) {
        int total = calculateBill(username);

        if (total == 0) {
            System.out.println("No Bookings Found to Export!");
            return;
        }

        try {
            String fileName = username + "_bill.txt";
            FileWriter fw = new FileWriter(fileName);

            fw.write("------ HOTEL BILL ------\n");
            fw.write("Customer: " + username + "\n");
            fw.write("Total Rooms Booked: " + (total / 1500) + "\n");
            fw.write("Amount to Pay: ₹" + total + "\n");
            fw.write("------------------------\n");
            fw.close();

            System.out.println("Bill Exported Successfully!");
            System.out.println("File saved as: " + fileName);

        } catch (Exception e) {
            System.out.println("Error Exporting Bill!");
        }
    }
}
