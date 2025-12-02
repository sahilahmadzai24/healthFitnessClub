package org.example;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("=====================================");
            System.out.println(" Welcome to the Health & Fitness Club ");
            System.out.println("=====================================");
            System.out.println("Select your role:");
            System.out.println("1. Member");
            System.out.println("2. Trainer");
            System.out.println("3. Admin");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    memberMenu(sc);
                    break;
                case 2:
                    trainerMenu(sc);
                    break;
                case 3:
                    adminMenu(sc);
                    break;
                case 4:
                    System.out.println("We hope to see you again. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    //MEMBER MENU START POINT, helper functions below but this is the main one
    private static void memberMenu(Scanner sc) {
        while (true) {
            System.out.println("\n===== MEMBER ACCESS =====");
            System.out.println("1. I am an existing member (Login)");
            System.out.println("2. I am not a member (Register)");
            System.out.println("0. Back to main menu");
            System.out.print("Enter choice: ");

            String input = sc.nextLine();

            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            switch (choice) {
                case 1:
                    handleMemberLogin(sc);
                    break;
                case 2:
                    handleMemberRegistration(sc);
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void handleMemberLogin(Scanner sc) {
        while (true) {
            System.out.print("\nEnter your Member ID: ");
            String input = sc.nextLine();

            int memberId;
            try {
                memberId = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Try again.");
                continue;
            }

            //check if member exists in DB
            String fullName = MemberOperations.getMemberNameById(memberId);

            if (fullName == null) {
                System.out.println("No member found with ID: " + memberId);
                System.out.println("1. Try again");
                System.out.println("2. I'm not a member (Register)");
                System.out.print("Enter choice: ");
                String c = sc.nextLine();

                if (c.equals("1")) {
                    continue;
                } else if (c.equals("2")) {
                    handleMemberRegistration(sc);
                    return;
                } else {
                    System.out.println("Invalid choice.");
                }
            } else {
                System.out.println("\nWelcome back, " + fullName + " (Member ID: " + memberId + ")!");
                memberActions(sc, memberId, fullName);
                return;
            }
        }
    }

    private static void handleMemberRegistration(Scanner sc) {
        System.out.println("\n--- New Member Registration ---");

        System.out.print("Full name: ");
        String fullName = sc.nextLine();

        System.out.print("Email: ");
        String email = sc.nextLine();

        System.out.print("Date of birth (YYYY-MM-DD): ");
        String dob = sc.nextLine();

        System.out.print("Gender: ");
        String gender = sc.nextLine();

        System.out.print("Phone number: ");
        String phone = sc.nextLine();

        MemberOperations.registerMember(fullName, email, dob, gender, phone);
    }

    private static void memberActions(Scanner sc, int memberId, String fullName) {
        while (true) {
            System.out.println("\n===== MEMBER ACTIONS =====");
            System.out.println("Welcome, " + fullName + " (ID: " + memberId + ")");
            System.out.println("1. Update personal information");
            System.out.println("2. Add a new fitness goal");
            System.out.println("3. Update goal progress");
            System.out.println("4. Add new health metric");
            System.out.println("5. View health history");
            System.out.println("6. View dashboard");
            System.out.println("0. Logout");
            System.out.print("Enter choice: ");

            String input = sc.nextLine();
            int choice;

            try {
                choice = Integer.parseInt(input);
            } catch (Exception e) {
                System.out.println("Invalid choice.");
                continue;
            }

            switch (choice) {
                case 1:
                    handleUpdateMemberInfo(sc, memberId);
                    break;

                case 2:
                    handleAddFitnessGoal(sc, memberId);
                    break;

                case 3:
                    handleUpdateGoalProgress(sc, memberId);
                    break;

                case 4:
                    handleAddHealthMetric(sc, memberId);
                    break;

                case 5:
                    MemberOperations.viewHealthHistory(memberId);
                    break;

                case 6:
                    MemberOperations.showDashboard(memberId);
                    break;

                case 0:
                    return;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void handleUpdateMemberInfo(Scanner sc, int memberId) {
        System.out.println("\n--- Update Personal Information ---");

        System.out.print("New full name: ");
        String name = sc.nextLine();

        System.out.print("New phone number: ");
        String phone = sc.nextLine();

        System.out.print("New email: ");
        String email = sc.nextLine();

        System.out.print("New gender: ");
        String gender = sc.nextLine();

        MemberOperations.updateMemberInfo(memberId, name, phone, email, gender);

        System.out.println("\nPersonal information updated!");

        //show updated name (even if name hasn't been updated)
        String updatedName = MemberOperations.getMemberNameById(memberId);

        //display member details
        MemberOperations.displayMemberDetails(memberId);

        //uses previous function to get updated name (if user updated name)
        System.out.println("Welcome, " + updatedName + " (ID: " + memberId + ")");
    }

    private static void handleAddFitnessGoal(Scanner sc, int memberId) {
        System.out.println("\n--- Add New Fitness Goal ---");

        System.out.print("Goal type (e.g., weight loss, muscle gain): ");
        String goalType = sc.nextLine();

        System.out.print("Description: ");
        String description = sc.nextLine();

        System.out.print("Target value: ");
        double targetValue = Double.parseDouble(sc.nextLine());

        System.out.print("Current value: ");
        double currentValue = Double.parseDouble(sc.nextLine());

        System.out.print("Target date (YYYY-MM-DD): ");
        String targetDate = sc.nextLine();

        MemberOperations.addFitnessGoal(memberId, goalType, targetValue, currentValue, description, targetDate);

        System.out.println("\nFitness goal added!");

        //display most recent goal
        MemberOperations.displayLatestGoal(memberId);
    }

    private static void handleUpdateGoalProgress(Scanner sc, int memberId) {
        System.out.println("\n--- Update Goal Progress ---");

        //show all goals first
        MemberOperations.displayAllGoalsForMember(memberId);

        System.out.print("\nEnter goal ID to update: ");
        int goalId = Integer.parseInt(sc.nextLine());

        //check if the goal exists (id)
        if (!MemberOperations.fitnessGoalExists(goalId, memberId)) {
            System.out.println("No fitness goal found with ID " + goalId + " for this member.");
            return;
        }

        System.out.print("New current value: ");
        double newValue = Double.parseDouble(sc.nextLine());

        MemberOperations.updateGoalProgress(goalId, newValue);

        //show updated details
        MemberOperations.displayGoalDetails(goalId);
    }

    private static void handleAddHealthMetric(Scanner sc, int memberId) {
        System.out.println("\n--- Add New Health Metric ---");

        System.out.print("Height (cm): ");
        int height = Integer.parseInt(sc.nextLine());

        System.out.print("Weight (kg): ");
        int weight = Integer.parseInt(sc.nextLine());

        System.out.print("Heart Rate (bpm): ");
        int hr = Integer.parseInt(sc.nextLine());

        MemberOperations.addHealthMetric(memberId, height, weight, hr);

        System.out.println("\nHealth metric recorded successfully!");

        //show the health metric that was just inserted
        MemberOperations.displayLatestHealthMetric(memberId);
    }

    private static void trainerMenu(Scanner sc) {
        System.out.println("\n--- TRAINER ACCESS ---");
        System.out.println("1. I am a trainer (login)");
        System.out.println("2. I am not a trainer (register)");
        System.out.println("0. Back");
        System.out.print("Enter choice: ");

        String input = sc.nextLine();

        switch (input) {
            case "1":
                handleTrainerLogin(sc);
                break;
            case "2":
                handleTrainerRegistration(sc);
                break;
            case "0":
                return;
            default:
                System.out.println("Invalid option.");
        }
    }

    private static void handleTrainerLogin(Scanner sc) {
        while (true) {
            System.out.print("Enter your Trainer ID: ");
            String idInput = sc.nextLine();

            int trainerId;
            try {
                trainerId = Integer.parseInt(idInput);
            } catch (NumberFormatException e) {
                System.out.println("Invalid ID. Try again.");
                continue;
            }

            String name = TrainerOperations.getTrainerNameById(trainerId);

            if (name != null) {
                System.out.println("\nWelcome back, " + name + " (Trainer ID: " + trainerId + ")");
                trainerActions(sc, trainerId, name);
                return;
            }

            System.out.println("\nTrainer ID not found.");
            System.out.println("1. Try again");
            System.out.println("2. Register as a trainer");
            System.out.println("0. Back");
            System.out.print("Choose option: ");

            String choice = sc.nextLine();

            switch (choice) {
                case "1":
                    break;
                case "2":
                    handleTrainerRegistration(sc);
                    return;
                case "0":
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void handleTrainerRegistration(Scanner sc) {
        System.out.println("\n--- New Trainer Registration ---");

        System.out.print("Full name: ");
        String name = sc.nextLine();

        System.out.print("Email: ");
        String email = sc.nextLine();

        TrainerOperations.addTrainer(name, email);

        System.out.println("\nTrainer registered successfully!");
    }

    private static void trainerActions(Scanner sc, int trainerId, String fullName) {
        while (true) {
            System.out.println("\n===== TRAINER MENU =====");
            System.out.println("Welcome, " + fullName + " (Trainer ID: " + trainerId + ")");
            System.out.println("1. Add availability");
            System.out.println("2. View availability");
            System.out.println("3. View schedule");
            System.out.println("0. Logout");
            System.out.print("Enter choice: ");

            String input = sc.nextLine();

            switch (input) {
                case "1":
                    handleAddAvailability(sc, trainerId);
                    break;
                case "2":
                    TrainerOperations.showAvailability(trainerId);
                    break;
                case "3":
                    TrainerOperations.viewSchedule(trainerId);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid selection.");
            }
        }
    }

    private static void handleAddAvailability(Scanner sc, int trainerId) {
        System.out.println("\n--- Add Availability ---");

        System.out.print("Enter start time (YYYY-MM-DD HH:MM): ");
        String start = sc.nextLine();

        System.out.print("Enter end time (YYYY-MM-DD HH:MM): ");
        String end = sc.nextLine();

        boolean success = TrainerOperations.addAvailability(trainerId, start, end);

        if (success) {
            TrainerOperations.displayLatestAvailability(trainerId);
        }
    }

    private static void adminMenu(Scanner sc) {

        while (true) {
            System.out.println("\n===== ADMIN PANEL =====");
            System.out.println("1. Room Booking");
            System.out.println("2. Create Room");
            System.out.println("3. Create PT Session");
            System.out.println("4. Create Class");
            System.out.println("5. Update Class Schedule");
            System.out.println("6. Update PT Session Schedule");
            System.out.println("0. Back to Main Menu");
            System.out.print("Enter choice: ");

            String input = sc.nextLine();
            int choice;

            try {
                choice = Integer.parseInt(input);
            } catch (Exception e) {
                System.out.println("Invalid choice. Try again.");
                continue;
            }

            switch (choice) {
                case 1:
                    adminRoomBookingMenu(sc);
                    break;
                case 2:
                    handleCreateRoom(sc);
                    break;
                case 3:
                    handleCreatePTSession(sc);
                    break;
                case 4:
                    handleCreateClass(sc);
                    break;
                case 5:
                    handleUpdateClassSchedule(sc);
                    break;
                case 6:
                    handleUpdatePTSessionSchedule(sc);
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void adminRoomBookingMenu(Scanner sc) {

        while (true) {
            System.out.println("\n--- ROOM BOOKING ---");
            System.out.println("1. Assign room to PT session");
            System.out.println("2. Assign room to class");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");

            int choice;
            try { choice = Integer.parseInt(sc.nextLine()); }
            catch (Exception e) { System.out.println("Invalid choice"); continue; }

            switch (choice) {
                case 1:
                    handleAssignRoomToPT(sc);
                    break;

                case 2:
                    handleAssignRoomToClass(sc);
                    break;

                case 0:
                    return;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void handleAssignRoomToPT(Scanner sc) {
        System.out.println("\n--- Assign Room to PT Session ---");

        showPTSessions();
        showRooms();

        System.out.print("\nEnter PT session ID: ");
        int sessionId = Integer.parseInt(sc.nextLine());

        System.out.print("Enter room ID: ");
        int roomId = Integer.parseInt(sc.nextLine());

        AdminOperations.assignRoomToPTSession(sessionId, roomId);
    }

    private static void handleAssignRoomToClass(Scanner sc) {
        System.out.println("\n--- Assign Room to Class ---");

        showClasses();
        showRooms();

        System.out.print("\nEnter Class ID: ");
        int classId = Integer.parseInt(sc.nextLine());

        System.out.print("Enter Room ID: ");
        int roomId = Integer.parseInt(sc.nextLine());

        AdminOperations.assignRoomToClass(classId, roomId);
    }

    private static void showRooms() {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            ResultSet rs = stmt.executeQuery("SELECT room_id, room_name, room_number FROM rooms");

            System.out.println("\n--- ROOM LIST ---");
            while (rs.next()) {
                System.out.println("Room ID: " + rs.getInt("room_id") +
                        " | Name: " + rs.getString("room_name") +
                        " | Number: " + rs.getString("room_number"));
            }

        } catch (Exception e) {
            System.out.println("Error showing rooms: " + e.getMessage());
        }
    }

    private static void showPTSessions() {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            String query =
                    "SELECT ps.session_id, ps.session_time, " +
                            "       r.room_name, r.room_number, " +
                            "       t.full_name AS trainer_name " +
                            "FROM pt_sessions ps " +
                            "LEFT JOIN rooms r ON ps.room_id = r.room_id " +
                            "LEFT JOIN trainers t ON ps.trainer_id = t.trainer_id " +
                            "ORDER BY ps.session_time ASC";

            ResultSet rs = stmt.executeQuery(query);

            System.out.println("\n===== PT SESSIONS =====");

            while (rs.next()) {
                System.out.println(
                        "Session ID: " + rs.getInt("session_id") +
                                " | Time: " + rs.getString("session_time") +
                                " | Trainer: " + rs.getString("trainer_name") +
                                " | Room: " + rs.getString("room_name") +
                                " (" + rs.getString("room_number") + ")"
                );
            }

            System.out.println("========================\n");

        } catch (Exception e) {
            System.out.println("Error showing PT sessions: " + e.getMessage());
        }
    }

    private static void showClasses() {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            String query =
                    "SELECT gc.class_id, gc.class_name, gc.class_date, gc.capacity, " +
                            "       t.full_name AS trainer_name, " +
                            "       r.room_name, r.room_number " +
                            "FROM group_classes gc " +
                            "LEFT JOIN trainers t ON gc.trainer_id = t.trainer_id " +
                            "LEFT JOIN rooms r ON gc.room_id = r.room_id " +
                            "ORDER BY gc.class_date ASC";

            ResultSet rs = stmt.executeQuery(query);

            System.out.println("\n===== GROUP CLASSES =====");

            while (rs.next()) {
                System.out.println(
                        "Class ID: " + rs.getInt("class_id") +
                                " | " + rs.getString("class_name") +
                                " | Date: " + rs.getString("class_date") +
                                " | Trainer: " + rs.getString("trainer_name") +
                                " | Room: " + rs.getString("room_name") +
                                " (" + rs.getString("room_number") + ")" +
                                " | Capacity: " + rs.getInt("capacity")
                );
            }

            System.out.println("==========================\n");

        } catch (Exception e) {
            System.out.println("Error showing classes: " + e.getMessage());
        }
    }

    private static void handleCreateRoom(Scanner sc) {
        System.out.println("\n--- Create New Room ---");

        System.out.print("Room name: ");
        String name = sc.nextLine();

        System.out.print("Room number: ");
        String number = sc.nextLine();

        AdminOperations.addRoom(name, number);
    }

    private static void handleCreatePTSession(Scanner sc) {
        System.out.println("\n--- Create PT Session ---");

        System.out.print("Trainer ID: ");
        int trainerId = Integer.parseInt(sc.nextLine());

        System.out.print("Session time (YYYY-MM-DD HH:MM): ");
        String time = sc.nextLine();

        AdminOperations.createPtSession(trainerId, time);
    }

    private static void handleCreateClass(Scanner sc) {
        System.out.println("\n--- Create Class ---");

        System.out.print("Class name: ");
        String name = sc.nextLine();

        System.out.print("Class date (YYYY-MM-DD HH:MM): ");
        String date = sc.nextLine();

        System.out.print("Trainer ID: ");
        int trainerId = Integer.parseInt(sc.nextLine());

        System.out.print("Capacity: ");
        int cap = Integer.parseInt(sc.nextLine());

        showRooms();
        System.out.print("Room ID: ");
        int roomId = Integer.parseInt(sc.nextLine());

        AdminOperations.createClass(name, date, trainerId, cap, roomId);
    }

    private static void handleUpdateClassSchedule(Scanner sc) {
        System.out.println("\n--- UPDATE CLASS SCHEDULE ---");

        //show all classes
        showClasses();

        System.out.print("\nEnter Class ID to update: ");
        int classId;
        try {
            classId = Integer.parseInt(sc.nextLine());
        } catch (Exception e) {
            System.out.println("Invalid class ID.");
            return;
        }

        //check if class actually exists
        if (!AdminOperations.classExists(classId)) {
            System.out.println("Class ID not found. Returning to admin menu.");
            return;
        }

        while (true) {
            System.out.println("\nWhat would you like to update for class " + classId + "?");
            System.out.println("1. Class name");
            System.out.println("2. Class date/time");
            System.out.println("3. Trainer");
            System.out.println("4. Room");
            System.out.println("5. Capacity");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");

            String input = sc.nextLine();
            int choice;

            try { choice = Integer.parseInt(input); }
            catch (Exception e) { System.out.println("Invalid choice."); continue; }

            switch (choice) {
                case 1:
                    handleUpdateClassName(sc, classId);
                    break;
                case 2:
                    handleUpdateClassTime(sc, classId);
                    break;
                case 3:
                    handleUpdateClassTrainer(sc, classId);
                    break;
                case 4:
                    handleUpdateClassRoom(sc, classId);
                    break;
                case 5:
                    handleUpdateClassCapacity(sc, classId);
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void handleUpdateClassName(Scanner sc, int classId) {
        System.out.print("Enter new class name: ");
        String newName = sc.nextLine();

        AdminOperations.updateClassName(classId, newName);
    }

    private static void handleUpdateClassTime(Scanner sc, int classId) {

        //first show the class so we know the trainer
        int trainerId = AdminOperations.getTrainerForClass(classId);

        if (trainerId != -1) {
            System.out.println("\nTrainer availability for Trainer " + trainerId + ":");
            TrainerOperations.showAvailability(trainerId);
        }

        System.out.print("Enter new class date/time (YYYY-MM-DD HH:MM): ");
        String newTime = sc.nextLine();

        AdminOperations.updateClassTime(classId, newTime);
    }

    private static void handleUpdateClassTrainer(Scanner sc, int classId) {
        AdminOperations.updateClassTrainer(classId, sc);
    }

    private static void handleUpdateClassRoom(Scanner sc, int classId) {
        showRooms();
        System.out.print("Enter new room ID: ");
        int roomId;
        try {
            roomId = Integer.parseInt(sc.nextLine());
        } catch (Exception e) {
            System.out.println("Invalid room ID.");
            return;
        }

        AdminOperations.updateClassRoom(classId, roomId);
    }

    private static void handleUpdateClassCapacity(Scanner sc, int classId) {
        System.out.print("Enter new capacity: ");
        int cap;
        try {
            cap = Integer.parseInt(sc.nextLine());
        } catch (Exception e) {
            System.out.println("Invalid capacity.");
            return;
        }

        AdminOperations.updateClassCapacity(classId, cap);
    }

    private static void handleUpdatePTSessionSchedule(Scanner sc) {
        System.out.println("\n--- UPDATE PT SESSION SCHEDULE ---");

        //show pt sessions first
        showPTSessions();

        System.out.print("\nEnter PT Session ID to update: ");
        int sessionId;
        try {
            sessionId = Integer.parseInt(sc.nextLine());
        } catch (Exception e) {
            System.out.println("Invalid session ID.");
            return;
        }

        if (!AdminOperations.ptSessionExists(sessionId)) {
            System.out.println("PT session ID not found. Returning to admin menu.");
            return;
        }

        while (true) {
            System.out.println("\nWhat would you like to update for PT session " + sessionId + "?");
            System.out.println("1. Session time");
            System.out.println("2. Trainer");
            System.out.println("3. Room");
            System.out.println("0. Back");
            System.out.print("Enter choice: ");

            String input = sc.nextLine();
            int choice;

            try { choice = Integer.parseInt(input); }
            catch (Exception e) { System.out.println("Invalid choice."); continue; }

            switch (choice) {
                case 1:
                    handleUpdatePTSessionTime(sc, sessionId);
                    break;
                case 2:
                    handleUpdatePTSessionTrainer(sc, sessionId);
                    break;
                case 3:
                    handleUpdatePTSessionRoom(sc, sessionId);
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void handleUpdatePTSessionTime(Scanner sc, int sessionId) {

        int trainerId = AdminOperations.getTrainerForPTSession(sessionId);

        if (trainerId != -1) {
            System.out.println("\nTrainer availability for Trainer " + trainerId + ":");
            TrainerOperations.showAvailability(trainerId);   // <-- SHOW AVAILABILITY
        }

        System.out.print("Enter new session time (YYYY-MM-DD HH:MM): ");
        String newTime = sc.nextLine();

        AdminOperations.updatePtSessionTime(sessionId, newTime);
    }

    private static void handleUpdatePTSessionTrainer(Scanner sc, int sessionId) {
        AdminOperations.updatePtSessionTrainer(sessionId, sc);
    }

    private static void handleUpdatePTSessionRoom(Scanner sc, int sessionId) {
        showRooms();
        System.out.print("Enter new room ID: ");
        int roomId;
        try {
            roomId = Integer.parseInt(sc.nextLine());
        } catch (Exception e) {
            System.out.println("Invalid room ID.");
            return;
        }

        AdminOperations.updatePtSessionRoom(sessionId, roomId);
    }
}
