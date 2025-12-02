package org.example;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Scanner;

public class AdminOperations {
    private static boolean isRoomAvailable(int roomId, String startTime) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            //check PT session conflicts (1 hour duration)
            String overlapPT =
                    "SELECT session_id FROM pt_sessions " +
                            "WHERE room_id = " + roomId +
                            " AND (timestamp '" + startTime + "' < (session_time + INTERVAL '1 hour')) " +
                            " AND (timestamp '" + startTime + "' + INTERVAL '1 hour' > session_time)";

            ResultSet rs1 = stmt.executeQuery(overlapPT);
            if (rs1.next()) return false; //room is taken

            //check class conflicts (1 hour duration)
            String overlapClass =
                    "SELECT class_id FROM group_classes " +
                            "WHERE room_id = " + roomId +
                            " AND (timestamp '" + startTime + "' < (class_date + INTERVAL '1 hour')) " +
                            " AND (timestamp '" + startTime + "' + INTERVAL '1 hour' > class_date)";

            ResultSet rs2 = stmt.executeQuery(overlapClass);
            if (rs2.next()) return false; //room is taken

            return true;

        } catch (Exception e) {
            System.out.println("Error checking room availability: " + e.getMessage());
            return false;
        }
    }

    public static void assignRoomToPTSession(int sessionId, int roomId) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            // Get the session start time
            ResultSet rs = stmt.executeQuery(
                    "SELECT session_time FROM pt_sessions WHERE session_id = " + sessionId
            );

            if (!rs.next()) {
                System.out.println("PT session not found.");
                return;
            }

            String start = rs.getString("session_time");

            //room availability check
            if (!isRoomAvailable(roomId, start)) {
                System.out.println("Room is already booked at that time.");
                return;
            }

            //assign room
            stmt.executeUpdate(
                    "UPDATE pt_sessions SET room_id = " + roomId +
                            " WHERE session_id = " + sessionId
            );

            System.out.println("Room assigned to PT session.");

        } catch (Exception e) {
            System.out.println("Error assigning room: " + e.getMessage());
        }
    }

    public static void assignRoomToClass(int classId, int roomId) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            //class start time
            ResultSet rs = stmt.executeQuery(
                    "SELECT class_date FROM group_classes WHERE class_id = " + classId
            );

            if (!rs.next()) {
                System.out.println("Class not found.");
                return;
            }

            String start = rs.getString("class_date");

            //check room
            if (!isRoomAvailable(roomId, start)) {
                System.out.println("Room is already booked at that time.");
                return;
            }

            //assign room
            stmt.executeUpdate(
                    "UPDATE group_classes SET room_id = " + roomId +
                            " WHERE class_id = " + classId
            );

            System.out.println("Room assigned to class.");

        } catch (Exception e) {
            System.out.println("Error assigning room to class: " + e.getMessage());
        }
    }

    public static void createClass(String className, String classDate, int trainerId, int capacity, int roomId) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            //check room availability for the class time
            if (!isRoomAvailable(roomId, classDate)) {
                System.out.println("Cannot create class — room is already booked at that time.");
                return;
            }

            //trainer availability check
            if (!TrainerOperations.isTrainerAvailable(trainerId, classDate)) {
                System.out.println("Trainer is NOT available at that time.");
                return;
            }

            //create class
            String query =
                    "INSERT INTO group_classes (class_name, class_date, trainer_id, capacity, room_id) " +
                            "VALUES ('" + className + "', '" + classDate + "', " +
                            trainerId + ", " + capacity + ", " + roomId + ")";

            stmt.executeUpdate(query);

            System.out.println("Class created successfully.");

        } catch (Exception e) {
            System.out.println("Error creating class: " + e.getMessage());
        }
    }

    public static void addRoom(String roomName, String roomNumber) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            String query = "INSERT INTO rooms (room_name, room_number) " +
                    "VALUES ('" + roomName + "', '" + roomNumber + "')";

            stmt.executeUpdate(query);

            System.out.println("Room added: " + roomName + " (Number: " + roomNumber + ")");

        } catch (Exception e) {
            System.out.println("Error adding room: " + e.getMessage());
        }
    }

    public static void createPtSession(int trainerId, String sessionTime) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            //trainer availability check
            if (!TrainerOperations.isTrainerAvailable(trainerId, sessionTime)) {
                System.out.println("Trainer is NOT available at that time. PT session NOT created.");
                return;
            }

            //trainer double-booking check
            String overlapQuery =
                    "SELECT session_id FROM pt_sessions " +
                            "WHERE trainer_id = " + trainerId +
                            " AND session_time = timestamp '" + sessionTime + "'";

            ResultSet rs = stmt.executeQuery(overlapQuery);

            if (rs.next()) {
                System.out.println("Trainer already has a PT session at that time. Session NOT created.");
                return;
            }

            //insert the PT session
            String insert =
                    "INSERT INTO pt_sessions (trainer_id, session_time) " +
                            "VALUES (" + trainerId + ", '" + sessionTime + "')";

            stmt.executeUpdate(insert);
            System.out.println("PT session created (room not assigned yet).");

        } catch (Exception e) {
            System.out.println("Error creating PT session: " + e.getMessage());
        }
    }

    public static void updateClassName(int classId, String newName) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            int updated = stmt.executeUpdate(
                    "UPDATE group_classes SET class_name = '" + newName +
                            "' WHERE class_id = " + classId
            );

            if (updated == 0) {
                System.out.println("Class not found.");
            } else {
                System.out.println("Class name updated.");
            }

        } catch (Exception e) {
            System.out.println("Error updating class name: " + e.getMessage());
        }
    }

    public static void updateClassTime(int classId, String newDateTime) {

        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            // Load existing data
            ResultSet rs = stmt.executeQuery(
                    "SELECT trainer_id, room_id FROM group_classes WHERE class_id = " + classId
            );

            if (!rs.next()) {
                System.out.println("Class not found.");
                return;
            }

            int trainerId = rs.getInt("trainer_id");
            int roomId = rs.getInt("room_id");

            //check trainer availability
            if (!TrainerOperations.isTrainerAvailable(trainerId, newDateTime)) {
                System.out.println("Trainer is NOT available at that time.");
                return;
            }

            //check room availability
            if (!isRoomAvailable(roomId, newDateTime)) {
                System.out.println("Room is NOT available at that time.");
                return;
            }

            //update
            stmt.executeUpdate(
                    "UPDATE group_classes SET class_date = timestamp '" + newDateTime +
                            "' WHERE class_id = " + classId
            );

            System.out.println("Class time updated.");

        } catch (Exception e) {
            System.out.println("Error updating class time: " + e.getMessage());
        }
    }

    public static void updateClassTrainer(int classId, Scanner sc) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            showAllTrainers();

            System.out.print("Enter new trainer ID: ");
            int trainerId = Integer.parseInt(sc.nextLine());

            //show trainer availability
            TrainerOperations.showAvailability(trainerId);

            //show trainer schedule
            TrainerOperations.viewSchedule(trainerId);

            //get class time
            ResultSet rs = stmt.executeQuery(
                    "SELECT class_date FROM group_classes WHERE class_id = " + classId
            );

            if (!rs.next()) {
                System.out.println("Class not found.");
                return;
            }

            String classDate = rs.getString("class_date");

            //check trainer availability
            if (!TrainerOperations.isTrainerAvailable(trainerId, classDate)) {
                System.out.println("Trainer is NOT available at that time.");
                return;
            }

            //update
            stmt.executeUpdate(
                    "UPDATE group_classes SET trainer_id = " + trainerId +
                            " WHERE class_id = " + classId
            );

            System.out.println("Trainer updated for class.");

        } catch (Exception e) {
            System.out.println("Error updating class trainer: " + e.getMessage());
        }
    }

    public static void updateClassRoom(int classId, int newRoomId) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            //get date of class
            ResultSet rs = stmt.executeQuery(
                    "SELECT class_date FROM group_classes WHERE class_id = " + classId
            );

            if (!rs.next()) {
                System.out.println("Class not found.");
                return;
            }

            String classTime = rs.getString("class_date");

            //check room availability
            if (!isRoomAvailable(newRoomId, classTime)) {
                System.out.println("Room NOT available at that time.");
                return;
            }

            //update
            stmt.executeUpdate(
                    "UPDATE group_classes SET room_id = " + newRoomId +
                            " WHERE class_id = " + classId
            );

            System.out.println("Room updated for class.");

        } catch (Exception e) {
            System.out.println("Error updating class room: " + e.getMessage());
        }
    }

    public static void updateClassCapacity(int classId, int newCapacity) {

        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            int updated = stmt.executeUpdate(
                    "UPDATE group_classes SET capacity = " + newCapacity +
                            " WHERE class_id = " + classId
            );

            if (updated == 0) {
                System.out.println("Class not found.");
            } else {
                System.out.println("Class capacity updated.");
            }

        } catch (Exception e) {
            System.out.println("Error updating class capacity: " + e.getMessage());
        }
    }

    public static void updatePtSessionTime(int sessionId, String newTime) {

        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            //get pt session info
            ResultSet rs = stmt.executeQuery(
                    "SELECT trainer_id, room_id FROM pt_sessions WHERE session_id = " + sessionId
            );

            if (!rs.next()) {
                System.out.println("PT session not found.");
                return;
            }

            int trainerId = rs.getInt("trainer_id");
            int roomId = rs.getInt("room_id");

            //check trainer availability
            if (!TrainerOperations.isTrainerAvailable(trainerId, newTime)) {
                System.out.println("Trainer NOT available at that time.");
                return;
            }

            //check room availability
            if (roomId != 0 && !isRoomAvailable(roomId, newTime)) {
                System.out.println("Room NOT available at that time.");
                return;
            }

            stmt.executeUpdate(
                    "UPDATE pt_sessions SET session_time = timestamp '" + newTime +
                            "' WHERE session_id = " + sessionId
            );

            System.out.println("PT session time updated.");

        } catch (Exception e) {
            System.out.println("Error updating PT session time: " + e.getMessage());
        }
    }

    public static void updatePtSessionTrainer(int sessionId, Scanner sc) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            //show all trainers
            showAllTrainers();

            System.out.print("Enter new trainer ID: ");
            int trainerId = Integer.parseInt(sc.nextLine());

            //show trainer availability
            TrainerOperations.showAvailability(trainerId);

            //show schedule of trainer
            TrainerOperations.viewSchedule(trainerId);

            //gt pt session time
            ResultSet rs = stmt.executeQuery(
                    "SELECT session_time FROM pt_sessions WHERE session_id = " + sessionId
            );

            if (!rs.next()) {
                System.out.println("PT session not found.");
                return;
            }

            String sessionTime = rs.getString("session_time");

            //check trainer availability
            if (!TrainerOperations.isTrainerAvailable(trainerId, sessionTime)) {
                System.out.println("Trainer is NOT available at that time.");
                return;
            }

            //update
            stmt.executeUpdate(
                    "UPDATE pt_sessions SET trainer_id = " + trainerId +
                            " WHERE session_id = " + sessionId
            );

            System.out.println("Trainer updated for PT session.");

        } catch (Exception e) {
            System.out.println("Error updating PT session trainer: " + e.getMessage());
        }
    }

    public static void updatePtSessionRoom(int sessionId, int newRoomId) {

        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            //get pt session time
            ResultSet rs = stmt.executeQuery(
                    "SELECT session_time FROM pt_sessions WHERE session_id = " + sessionId
            );

            if (!rs.next()) {
                System.out.println("PT session not found.");
                return;
            }

            String sessionTime = rs.getString("session_time");

            //check room availability
            if (!isRoomAvailable(newRoomId, sessionTime)) {
                System.out.println("Room is NOT available at that time.");
                return;
            }

            stmt.executeUpdate(
                    "UPDATE pt_sessions SET room_id = " + newRoomId +
                            " WHERE session_id = " + sessionId
            );

            System.out.println("Room updated for PT session.");

        } catch (Exception e) {
            System.out.println("Error updating PT session room: " + e.getMessage());
        }
    }

    public static void showAllTrainers() {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            ResultSet rs = stmt.executeQuery(
                    "SELECT trainer_id, full_name, email FROM trainers ORDER BY trainer_id"
            );

            System.out.println("\n===== TRAINER LIST =====");
            while (rs.next()) {
                System.out.println("Trainer ID: " + rs.getInt("trainer_id") +
                        " | Name: " + rs.getString("full_name") +
                        " | Email: " + rs.getString("email"));
            }
            System.out.println("========================\n");

        } catch (Exception e) {
            System.out.println("Error showing trainers: " + e.getMessage());
        }
    }

    public static boolean classExists(int classId) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT 1 FROM group_classes WHERE class_id = " + classId
            );
            return rs.next();
        } catch (Exception e) {
            System.out.println("Error checking class: " + e.getMessage());
            return false;
        }
    }

    public static boolean ptSessionExists(int sessionId) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT 1 FROM pt_sessions WHERE session_id = " + sessionId
            );
            return rs.next();
        } catch (Exception e) {
            System.out.println("Error checking PT session: " + e.getMessage());
            return false;
        }
    }

    public static int getTrainerForClass(int classId) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            ResultSet rs = stmt.executeQuery(
                    "SELECT trainer_id FROM group_classes WHERE class_id = " + classId
            );

            if (rs.next()) return rs.getInt("trainer_id");
            return -1;

        } catch (Exception e) {
            System.out.println("Error getting trainer: " + e.getMessage());
            return -1;
        }
    }

    public static int getTrainerForPTSession(int sessionId) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            ResultSet rs = stmt.executeQuery(
                    "SELECT trainer_id FROM pt_sessions WHERE session_id = " + sessionId
            );

            if (rs.next()) return rs.getInt("trainer_id");
            return -1;

        } catch (Exception e) {
            System.out.println("Error getting trainer: " + e.getMessage());
            return -1;
        }
    }
}
