package org.example;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class TrainerOperations {

    //add a new availability window for a trainer and check if it overlaps with other availabilities
    public static boolean addAvailability(int trainer_id, String start_time, String end_time) {

        try {
            Connection connection = DBConnection.getConnection();
            Statement statement = connection.createStatement();

            //check overlap of availability
            String checkQuery =
                    "SELECT * FROM trainer_availability " +
                            "WHERE trainer_id = " + trainer_id +
                            " AND ('" + start_time + "' < end_time AND '" + end_time + "' > start_time)";

            ResultSet rs = statement.executeQuery(checkQuery);

            if (rs.next()) {
                System.out.println("Cannot add availability: Overlaps with an existing time slot.");
                return false;
            }

            //insert new availability
            String insertQuery =
                    "INSERT INTO trainer_availability (trainer_id, start_time, end_time) " +
                            "VALUES (" + trainer_id + ", '" + start_time + "', '" + end_time + "')";

            statement.executeUpdate(insertQuery);
            System.out.println("Availability added successfully.");
            return true;

        } catch (Exception e) {
            System.out.println("Error adding availability: " + e.getMessage());
            return false;
        }
    }


    //show all availability slots for trainer
    public static void showAvailability(int trainer_id) {
        try {
            Connection connection = DBConnection.getConnection();
            Statement statement = connection.createStatement();

            String query = "SELECT * FROM trainer_availability WHERE trainer_id = " + trainer_id +
                    " ORDER BY start_time ASC";

            ResultSet rs = statement.executeQuery(query);

            System.out.println("\n--- Trainer Availability for Trainer " + trainer_id + " ---");

            while (rs.next()) {
                System.out.println(
                        "Slot ID " + rs.getInt("availability_id") +
                                " | Start: " + rs.getString("start_time") +
                                " | End: " + rs.getString("end_time")
                );
            }

        } catch (Exception e) {
            System.out.println("Error showing availability: " + e.getMessage());
        }
    }

    //view a trainer's pt sessions and classes assigned
    public static void viewSchedule(int trainer_id) {
        try {
            Connection connection = DBConnection.getConnection();
            Statement statement = connection.createStatement();

            System.out.println("\n--- TRAINER SCHEDULE (Trainer ID: " + trainer_id + ") ---");

            //pt session
            String ptQuery =
                    "SELECT ps.session_time, r.room_name, r.room_number " +
                            "FROM pt_sessions ps " +
                            "LEFT JOIN rooms r ON ps.room_id = r.room_id " +
                            "WHERE ps.trainer_id = " + trainer_id +
                            " ORDER BY ps.session_time ASC";

            var ptRS = statement.executeQuery(ptQuery);

            System.out.println("\nAssigned Personal Training Sessions:");
            boolean hasPT = false;

            while (ptRS.next()) {
                hasPT = true;
                System.out.println(" • " + ptRS.getString("session_time") +
                        " | Room: " + ptRS.getString("room_name") +
                        " (" + ptRS.getString("room_number") + ")");
            }

            if (!hasPT) {
                System.out.println(" • No assigned PT sessions.");
            }

            //class
            String classQuery =
                    "SELECT gc.class_name, gc.class_date, gc.capacity, " +
                            "       r.room_name, r.room_number " +
                            "FROM group_classes gc " +
                            "LEFT JOIN rooms r ON gc.room_id = r.room_id " +
                            "WHERE gc.trainer_id = " + trainer_id +
                            " ORDER BY gc.class_date ASC";

            var classRS = statement.executeQuery(classQuery);

            System.out.println("\nAssigned Group Classes:");
            boolean hasClasses = false;

            while (classRS.next()) {
                hasClasses = true;
                System.out.println(" • " + classRS.getString("class_name") +
                        " | Date: " + classRS.getString("class_date") +
                        " | Capacity: " + classRS.getInt("capacity") +
                        " | Room: " + classRS.getString("room_name") +
                        " (" + classRS.getString("room_number") + ")");
            }

            if (!hasClasses) {
                System.out.println(" • No assigned group classes.");
            }

        } catch (Exception e) {
            System.out.println("Error showing trainer schedule: " + e.getMessage());
        }
    }

    //for testing
    public static void addTrainer(String full_name, String email) {
        try {
            Connection connection = DBConnection.getConnection();
            Statement stmt = connection.createStatement();

            stmt.executeUpdate(
                    "INSERT INTO trainers (full_name, email) VALUES ('" +
                            full_name + "', '" + email + "')"
            );

            System.out.println("Trainer added.");

        } catch (Exception e) {
            System.out.println("Error adding trainer: " + e.getMessage());
        }
    }

    //for testing
    public static void deleteTrainer(int trainerId) {
        try {
            Connection connection = DBConnection.getConnection();
            Statement stmt = connection.createStatement();

            // delete assigned sessions/classes to avoid FK violation
            stmt.executeUpdate("DELETE FROM pt_sessions WHERE trainer_id = " + trainerId);
            stmt.executeUpdate("DELETE FROM group_classes WHERE trainer_id = " + trainerId);

            stmt.executeUpdate("DELETE FROM trainers WHERE trainer_id = " + trainerId);

            System.out.println("Trainer deleted.");

        } catch (Exception e) {
            System.out.println("Error deleting trainer: " + e.getMessage());
        }
    }

    public static boolean isTrainerAvailable(int trainerId, String startTime) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            String query =
                    "SELECT * FROM trainer_availability " +
                            "WHERE trainer_id = " + trainerId +
                            " AND timestamp '" + startTime + "' >= start_time " +
                            " AND timestamp '" + startTime + "' < end_time";

            ResultSet rs = stmt.executeQuery(query);

            return rs.next();   // true = available, false = unavailable

        } catch (Exception e) {
            System.out.println("Error checking trainer availability: " + e.getMessage());
            return false;
        }
    }

    public static String getTrainerNameById(int trainerId) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            String query = "SELECT full_name FROM trainers WHERE trainer_id = " + trainerId;
            ResultSet rs = stmt.executeQuery(query);

            if (rs.next()) {
                return rs.getString("full_name");
            }
        } catch (Exception e) {
            System.out.println("Error checking trainer: " + e.getMessage());
        }
        return null;  //trainer not found
    }

    public static void displayLatestAvailability(int trainerId) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            String query = "SELECT * FROM trainer_availability " +
                    "WHERE trainer_id = " + trainerId +
                    " ORDER BY availability_id DESC LIMIT 1";

            ResultSet rs = stmt.executeQuery(query);

            if (rs.next()) {
                System.out.println("\n--- Newly Added Availability ---");
                System.out.println("Slot ID: " + rs.getInt("availability_id"));
                System.out.println("Start: " + rs.getString("start_time"));
                System.out.println("End: " + rs.getString("end_time"));
            }

        } catch (Exception e) {
            System.out.println("Error fetching latest availability: " + e.getMessage());
        }
    }
}
