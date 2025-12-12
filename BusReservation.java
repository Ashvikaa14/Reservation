import java.sql.*;
import java.util.Scanner;

public class BusReservation {

    static final String URL = "jdbc:mysql://localhost:3306/busdb";
    static final String USER = "root";
    static final String PASS = "";  // change this

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int choice;

        while (true) {
            System.out.println("\n=== BUS RESERVATION SYSTEM (MySQL) ===");
            System.out.println("1. View Available Seats");
            System.out.println("2. Book a Seat");
            System.out.println("3. Cancel a Seat");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    viewSeats();
                    break;
                case 2:
                    bookSeat(sc);
                    break;
                case 3:
                    cancelSeat(sc);
                    break;
                case 4:
                    System.out.println("Thank you for using the system!");
                    System.exit(0);
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // View seat availability
    static void viewSeats() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASS)) {
            String sql = "SELECT seat_no, is_booked FROM seats";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n--- Seat Status (From Database) ---");
            while (rs.next()) {
                int seat = rs.getInt("seat_no");
                boolean booked = rs.getBoolean("is_booked");

                System.out.println("Seat " + seat + " : " + (booked ? "Booked" : "Available"));
            }

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // Book a seat
    static void bookSeat(Scanner sc) {
        System.out.print("Enter seat number to book (1-20): ");
        int seat = sc.nextInt();

        try (Connection con = DriverManager.getConnection(URL, USER, PASS)) {

            // Check if already booked
            String check = "SELECT is_booked FROM seats WHERE seat_no = ?";
            PreparedStatement psCheck = con.prepareStatement(check);
            psCheck.setInt(1, seat);
            ResultSet rs = psCheck.executeQuery();

            if (rs.next() && rs.getBoolean("is_booked")) {
                System.out.println("Seat already booked!");
                return;
            }

            // Book seat
            String sql = "UPDATE seats SET is_booked = 1 WHERE seat_no = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, seat);
            ps.executeUpdate();

            System.out.println("Seat " + seat + " booked successfully!");

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // Cancel booking
    static void cancelSeat(Scanner sc) {
        System.out.print("Enter seat number to cancel (1-20): ");
        int seat = sc.nextInt();

        try (Connection con = DriverManager.getConnection(URL, USER, PASS)) {

            // Check if seat is NOT booked
            String check = "SELECT is_booked FROM seats WHERE seat_no = ?";
            PreparedStatement psCheck = con.prepareStatement(check);
            psCheck.setInt(1, seat);
            ResultSet rs = psCheck.executeQuery();

            if (rs.next() && !rs.getBoolean("is_booked")) {
                System.out.println("Seat is not booked yet!");
                return;
            }

            // Cancel booking
            String sql = "UPDATE seats SET is_booked = 0 WHERE seat_no = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, seat);
            ps.executeUpdate();

            System.out.println("Seat " + seat + " has been canceled!");

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
