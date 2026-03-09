package com.learnJDBC;

import java.util.Scanner;
import java.sql.*;

public class HospitalManagementSystem {

    // Database connection done here
    private static final String url = "jdbc:mysql://localhost:3306/hospital";
    private static final String username = "root";
    private static final String password = "Haniksha_8597";

    public static void main(String[] args) {
        try {
            // Load MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace(); // Shown error if driver not found
        }

        Scanner scanner = new Scanner(System.in);

        try {
            // connection to MySQL
            Connection connection = DriverManager.getConnection(url, username, password);

            // Created objects for Patient and Doctor classes
            Patient patient = new Patient(connection, scanner);
            Doctor doctor = new Doctor(connection);

            // menu
            while (true) {
                System.out.println("Hospital Management System");
                System.out.println("1. Add Patient");
                System.out.println("2. View Patients");
                System.out.println("3. View Doctors");
                System.out.println("4. Book Appointment");
                System.out.println("5. Exit");
                System.out.print("Please Enter Your Choice: ");

                int choice = scanner.nextInt();

                switch (choice) {
                    case 1:
                        patient.addPatient(); // Add new patient
                        break;
                    case 2:
                        patient.viewPatients(); // Show all patients
                        break;
                    case 3:
                        doctor.viewDoctors(); // Show all doctors
                        break;
                    case 4:
                        // Book an appointment with doctor & patient
                        bookAppointment(patient, doctor, connection, scanner);
                        break;
                    case 5:
                        // Exit system
                        System.out.println("THANK YOU! FOR USING HOSPITAL MANAGEMENT SYSTEM!");
                        return;
                    default:
                        System.out.println("Please Enter Valid Input");
                }
                System.out.println(); // Line break for menu loop
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Show DB connection error
        }
    }

    // Method to book appointment
    public static void bookAppointment(Patient patient, Doctor doctor, Connection connection, Scanner scanner) {
        System.out.print("Please Enter Patient ID: ");
        int patientID = scanner.nextInt();

        System.out.print("Please Enter Doctor ID: ");
        int doctorID = scanner.nextInt();

        System.out.print("Please Enter Appointment Date (YYYY-MM-DD): ");
        String appointmentDate = scanner.next();

        // Check if both patient and doctor exist
        if (patient.getPatientByID(patientID) && doctor.getDoctorByID(doctorID)) {

            // Check if doctor is free on that date
            if (checkDoctorAvailability(doctorID, appointmentDate, connection)) {
                String appointmentQuery = "INSERT INTO appointments (patients_id, doctor_id, appointment_date) VALUES (?, ?, ?)";

                try {
                    PreparedStatement preparedStatement = connection.prepareStatement(appointmentQuery);
                    preparedStatement.setInt(1, patientID);
                    preparedStatement.setInt(2, doctorID);
                    preparedStatement.setString(3, appointmentDate);

                    int rowsAffected = preparedStatement.executeUpdate();
                    if (rowsAffected > 0) {
                        System.out.println("Appointment Booked");
                    } else {
                        System.out.println("Appointment could not be booked");
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            } else {
                System.out.println("Doctor not available on this date!!");
            }
        } else {
            System.out.println("Either doctor or patient doesn't exist!!!");
        }
    }

    // Method to check if doctor is free on given date
    public static boolean checkDoctorAvailability(int doctorID, String appointmentDate, Connection connection) {
        String query = "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND appointment_date = ?";

        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, doctorID);
            preparedStatement.setString(2, appointmentDate);

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int count = resultSet.getInt(1);
                return count == 0; // Return true if no appointments
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
