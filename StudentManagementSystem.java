package Student;
import java.sql.*;
import java.util.*;

public class StudentManagementSystem {

    // ----- JDBC CREDENTIALS -----
    static final String URL = "jdbc:mysql://localhost:3306/student_db";
    static final String USER = "root";   // change if needed
    static final String PASS = "";   // change if needed

    // ---------------- GET DATABASE CONNECTION ----------------
    public static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // ---------------- MAIN MENU ----------------
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        int choice;

        while (true) {
            System.out.println("\n--- Student Management System (JDBC) ---");
            System.out.println("1. Add Student");
            System.out.println("2. View Students");
            System.out.println("3. Search Student");
            System.out.println("4. Delete Student");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    addStudent(sc);
                    break;
                case 2:
                    viewStudents();
                    break;
                case 3:
                    searchStudent(sc);
                    break;
                case 4:
                    deleteStudent(sc);
                    break;
                case 5:
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid Choice!");
            }
        }
    }

    // ---------------- ADD STUDENT ----------------
    static void addStudent(Scanner sc) {
        try (Connection con = getConnection()) {

            System.out.print("Enter Roll No: ");
            int roll = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter Name: ");
            String name = sc.nextLine();

            System.out.print("Enter Age: ");
            int age = sc.nextInt();

            String query = "INSERT INTO students VALUES(?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1, roll);
            ps.setString(2, name);
            ps.setInt(3, age);

            ps.executeUpdate();
            System.out.println("Student Added Successfully!");

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Error: Roll No already exists!");
        } catch (Exception e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // ---------------- VIEW STUDENTS ----------------
    static void viewStudents() {
        try (Connection con = getConnection()) {

            String query = "SELECT * FROM students";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println("Roll No: " + rs.getInt("roll_no")
                        + ", Name: " + rs.getString("name")
                        + ", Age: " + rs.getInt("age"));
            }

            if (!found)
                System.out.println("No Students Available.");

        } catch (Exception e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // ---------------- SEARCH STUDENT ----------------
    static void searchStudent(Scanner sc) {
        try (Connection con = getConnection()) {

            System.out.print("Enter Roll No to Search: ");
            int roll = sc.nextInt();

            String query = "SELECT * FROM students WHERE roll_no = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, roll);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Student Found:");
                System.out.println("Roll No: " + rs.getInt("roll_no")
                        + ", Name: " + rs.getString("name")
                        + ", Age: " + rs.getInt("age"));
            } else {
                System.out.println("Student Not Found!");
            }

        } catch (Exception e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // ---------------- DELETE STUDENT ----------------
    static void deleteStudent(Scanner sc) {
        try (Connection con = getConnection()) {

            System.out.print("Enter Roll No to Delete: ");
            int roll = sc.nextInt();

            String query = "DELETE FROM students WHERE roll_no = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, roll);

            int rows = ps.executeUpdate();

            if (rows > 0)
                System.out.println("Student Deleted Successfully!");
            else
                System.out.println("Student Not Found!");

        } catch (Exception e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }
}
