package com.company;

import java.sql.*;
import java.util.Scanner;
import java.text.DecimalFormat;

public class EmployeeSalaryviewer {
    
    private static final String DB_URL = "jdbc:mysql://localhost:3306/company_db";
    private static final String USER = "root";
    private static final String PASS = "root";
    private static final Scanner SCANNER = new Scanner(System.in);
    
    // Helper method for Java 8 compatibility
    private static String repeatChar(char ch, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(ch);
        }
        return sb.toString();
    }
    
    public static void main(String[] args) {
        System.out.println(repeatChar('=', 50));
        System.out.println("       EMPLOYEE SALARY VIEWER SYSTEM");
        System.out.println(repeatChar('=', 50));
        
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            System.out.println("✅ Connected to database successfully!");
            
            boolean running = true;
            while (running) {
                displayMenu();
                System.out.print("\nEnter your choice: ");
                int choice = SCANNER.nextInt();
                
                switch (choice) {
                    case 1:
                        viewEmployee(conn);
                        break;
                    case 2:
                        viewAllEmployees(conn);
                        break;
                    case 0:
                        running = false;
                        System.out.println("\n👋 Thank you for using our system!");
                        break;
                    default:
                        System.out.println("❌ Invalid choice!");
                }
                
                if (running) {
                    System.out.print("\nPress Enter to continue...");
                    SCANNER.nextLine();
                    SCANNER.nextLine(); // Wait for Enter
                }
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Database error: " + e.getMessage());
        } finally {
            SCANNER.close();
        }
    }
    
    private static void displayMenu() {
        System.out.println("\n" + repeatChar('=', 40));
        System.out.println("          MAIN MENU");
        System.out.println(repeatChar('=', 40));
        System.out.println("1. View Employee by ID");
        System.out.println("2. View All Employees");
        System.out.println("0. Exit");
        System.out.println(repeatChar('=', 40));
    }
    
    private static void viewEmployee(Connection conn) throws SQLException {
        System.out.print("\nEnter Employee ID: ");
        int empId = SCANNER.nextInt();
        
        String sql = "SELECT * FROM employees WHERE emp_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, empId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                System.out.println("\n" + repeatChar('-', 40));
                System.out.println("Employee ID   : " + rs.getInt("emp_id"));
                System.out.println("Name          : " + rs.getString("name"));
                System.out.println("Salary        : ₹" + rs.getDouble("salary"));
                System.out.println("Department    : " + rs.getString("department"));
                System.out.println(repeatChar('-', 40));
            } else {
                System.out.println("\n❌ Employee not found!");
            }
        }
    }
    
    private static void viewAllEmployees(Connection conn) throws SQLException {
        String sql = "SELECT * FROM employees ORDER BY emp_id";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            System.out.println("\n" + repeatChar('=', 60));
            System.out.printf("%-10s %-20s %-15s %-15s\n", 
                "ID", "NAME", "SALARY", "DEPARTMENT");
            System.out.println(repeatChar('=', 60));
            
            while (rs.next()) {
                System.out.printf("%-10d %-20s ₹%-14.2f %-15s\n",
                    rs.getInt("emp_id"),
                    rs.getString("name"),
                    rs.getDouble("salary"),
                    rs.getString("department"));
            }
            System.out.println(repeatChar('=', 60));
        }
    }
}