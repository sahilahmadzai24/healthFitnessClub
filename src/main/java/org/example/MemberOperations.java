package org.example;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class MemberOperations {

    // User Registration: Create a new member with unique email and basic profile info
    public static void registerMember(String full_name, String email, String date_of_birth, String gender, String phone) {
        try {
            // create a connection to the PostgreSQL database
            Connection connection = DBConnection.getConnection();
            Statement statement = connection.createStatement();

            // INSERT query to add a new member
            String query = "INSERT INTO members (full_name, email, date_of_birth, gender, phone_number) " +
                    "VALUES ('" + full_name + "', '" + email + "', '" + date_of_birth + "', '" + gender + "', '" + phone + "')";

            // execute the query and update the database
            statement.executeUpdate(query);

            System.out.println("New member registered successfully!");

        } catch (Exception e) {
            // catches SQL, connection, or logical errors
            System.out.println("Error registering new member: " + e);
        }
    }

    // Updates an existing member’s personal details
    public static void updateMemberInfo(int member_id, String full_name, String phone_number, String email, String gender) {
        try {
            Connection connection = DBConnection.getConnection();
            Statement statement = connection.createStatement();

            // Update fields for the specific member
            String query = "UPDATE members SET " +
                    "full_name = '" + full_name + "', " +
                    "phone_number = '" + phone_number + "', " +
                    "email = '" + email + "', " +
                    "gender = '" + gender + "' " +
                    "WHERE member_id = " + member_id;

            statement.executeUpdate(query);
            System.out.println("Member info updated.");

        } catch (Exception e) {
            System.out.println("Error updating member info: " + e.getMessage());
        }
    }

    // Adds a goal entry for a member with an initial progress value
    public static void addFitnessGoal(int member_id, String goal_type, double target_value,
                                      double current_value, String description, String target_date) {
        try {
            Connection connection = DBConnection.getConnection();
            Statement statement = connection.createStatement();

            // Insert a new row into fitness_goals with starting progress and active status
            String query = "INSERT INTO fitness_goals (member_id, goal_type, target_value, current_value, description, target_date, is_active) " +
                    "VALUES (" + member_id + ", '" + goal_type + "', " + target_value + ", " +
                    current_value + ", '" + description + "', '" + target_date + "', TRUE)";

            statement.executeUpdate(query);
            System.out.println("Fitness goal added.");

        } catch (Exception e) {
            System.out.println("Error adding fitness goal: " + e.getMessage());
        }
    }

    // Updates the progress of a fitness goal and deactivates it if completed
    public static void updateGoalProgress(int goal_id, double new_current_value) {
        try {
            Connection connection = DBConnection.getConnection();
            Statement statement = connection.createStatement();

            // Update the current progress value
            String updateProgress = "UPDATE fitness_goals SET current_value = " + new_current_value +
                    " WHERE goal_id = " + goal_id;

            statement.executeUpdate(updateProgress);

            // Check if the goal is now completed
            String checkQuery = "SELECT target_value FROM fitness_goals WHERE goal_id = " + goal_id;
            var resultSet = statement.executeQuery(checkQuery);

            if (resultSet.next()) {
                double target = resultSet.getDouble("target_value");

                // If reached or passed target, mark goal as inactive
                if (new_current_value >= target) {
                    String deactivate = "UPDATE fitness_goals SET is_active = FALSE WHERE goal_id = " + goal_id;
                    statement.executeUpdate(deactivate);
                    System.out.println("Goal completed and marked as inactive.");
                } else {
                    System.out.println("Goal progress updated.");
                }
            }

        } catch (Exception e) {
            System.out.println("Error updating goal progress: " + e.getMessage());
        }
    }

    // Stores a new health metric entry for a member
    public static void addHealthMetric(int member_id, int height, int weight, int heart_rate) {
        try {
            Connection connection = DBConnection.getConnection();
            Statement statement = connection.createStatement();

            // Insert metric values; timestamp is auto-generated
            String query = "INSERT INTO health_metrics (member_id, height, weight, heart_rate) " +
                    "VALUES (" + member_id + ", " + height + ", " + weight + ", " + heart_rate + ")";

            statement.executeUpdate(query);
            System.out.println("Health metric recorded.");

        } catch (Exception e) {
            System.out.println("Error adding health metric: " + e.getMessage());
        }
    }

    // Retrieves and displays all health metric entries for a member
    public static void viewHealthHistory(int member_id) {
        try {
            Connection connection = DBConnection.getConnection();
            Statement statement = connection.createStatement();

            // Get all historical entries ordered by date (oldest → newest)
            String query = "SELECT metric_date, height, weight, heart_rate " +
                    "FROM health_metrics " +
                    "WHERE member_id = " + member_id +
                    " ORDER BY metric_date ASC";

            var resultSet = statement.executeQuery(query);

            System.out.println("\nHealth History for Member " + member_id + ":");

            while (resultSet.next()) {
                String date = resultSet.getString("metric_date");
                int height = resultSet.getInt("height");
                int weight = resultSet.getInt("weight");
                int heart = resultSet.getInt("heart_rate");

                System.out.println(date +
                        " | Height: " + height +
                        " | Weight: " + weight +
                        " | Heart Rate: " + heart);
            }

        } catch (Exception e) {
            System.out.println("Error viewing health history: " + e.getMessage());
        }
    }

    // Shows the dashboard for a member: latest health stats, active goals, past class count, and a placeholder for PT sessions
    public static void showDashboard(int member_id) {
        try {
            Connection connection = DBConnection.getConnection();
            Statement statement = connection.createStatement();

            System.out.println("\n--- MEMBER DASHBOARD ---");

            // 1. Latest health metric entry
            String healthQuery = "SELECT height, weight, heart_rate, metric_date FROM health_metrics " +
                    "WHERE member_id = " + member_id +
                    " ORDER BY metric_date DESC LIMIT 1";
            var healthRS = statement.executeQuery(healthQuery);

            System.out.println("\nLatest Health Stats:");
            if (healthRS.next()) {
                System.out.println("Height: " + healthRS.getInt("height"));
                System.out.println("Weight: " + healthRS.getInt("weight"));
                System.out.println("Heart Rate: " + healthRS.getInt("heart_rate"));
                System.out.println("Recorded on: " + healthRS.getString("metric_date"));
            } else {
                System.out.println("No health metrics recorded yet.");
            }

            // 2. Active fitness goals
            String goalsQuery = "SELECT goal_type, target_value, current_value, target_date " +
                    "FROM fitness_goals " +
                    "WHERE member_id = " + member_id + " AND is_active = TRUE";
            var goalsRS = statement.executeQuery(goalsQuery);

            System.out.println("\nActive Fitness Goals:");
            boolean hasGoals = false;
            while (goalsRS.next()) {
                hasGoals = true;
                System.out.println(goalsRS.getString("goal_type") +
                        " | Progress: " + goalsRS.getDouble("current_value") +
                        " / " + goalsRS.getDouble("target_value") +
                        " | Target Date: " + goalsRS.getString("target_date"));
            }
            if (!hasGoals) System.out.println("No active goals.");

            // 3. Past class attendance count
            String classQuery = "SELECT COUNT(*) AS past_classes FROM class_registrations cr " +
                    "JOIN group_classes gc ON cr.class_id = gc.class_id " +
                    "WHERE cr.member_id = " + member_id +
                    " AND gc.class_date < NOW() " +
                    "AND cr.attended = TRUE";
            var classRS = statement.executeQuery(classQuery);

            if (classRS.next()) {
                System.out.println("\nPast Classes Attended: " + classRS.getInt("past_classes"));
            }

            // 4. PT Sessions (placeholder)
            System.out.println("\nUpcoming PT Sessions:");
            System.out.println("No upcoming PT sessions.");

        } catch (Exception e) {
            System.out.println("Error showing dashboard: " + e.getMessage());
        }
    }

    // Deletes a member from the database (for testing only)
    public static void deleteMember(int member_id) {
        try {
            Connection connection = DBConnection.getConnection();
            Statement statement = connection.createStatement();

            String query = "DELETE FROM members WHERE member_id = " + member_id;

            statement.executeUpdate(query);
            System.out.println("Member " + member_id + " deleted.");

        } catch (Exception e) {
            System.out.println("Error deleting member: " + e.getMessage());
        }
    }

    //for testing deleting a fitness goal
    public static void deleteFitnessGoal(int goal_id) {
        try {
            Connection connection = DBConnection.getConnection();
            Statement statement = connection.createStatement();

            String query = "DELETE FROM fitness_goals WHERE goal_id = " + goal_id;

            int rows = statement.executeUpdate(query);

            if (rows > 0) {
                System.out.println("Fitness goal " + goal_id + " deleted.");
            } else {
                System.out.println("No goal found with ID: " + goal_id);
            }

        } catch (Exception e) {
            System.out.println("Error deleting fitness goal: " + e.getMessage());
        }
    }

    public static String getMemberNameById(int memberId) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            String query = "SELECT full_name FROM members WHERE member_id = " + memberId;

            ResultSet rs = stmt.executeQuery(query);

            if (rs.next()) {
                return rs.getString("full_name");
            }
        } catch (Exception e) {
            System.out.println("Error checking member: " + e);
        }

        return null;  // Not found
    }

    public static boolean fitnessGoalExists(int goalId, int memberId) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            String query = "SELECT goal_id FROM fitness_goals " +
                    "WHERE goal_id = " + goalId + " AND member_id = " + memberId;

            ResultSet rs = stmt.executeQuery(query);

            return rs.next();
        } catch (Exception e) {
            System.out.println("Error checking fitness goal: " + e.getMessage());
            return false;
        }
    }

    public static void displayGoalDetails(int goalId) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            String query = "SELECT * FROM fitness_goals WHERE goal_id = " + goalId;
            ResultSet rs = stmt.executeQuery(query);

            if (rs.next()) {
                System.out.println("\n--- Updated Goal Details ---");
                System.out.println("Goal ID: " + rs.getInt("goal_id"));
                System.out.println("Type: " + rs.getString("goal_type"));
                System.out.println("Description: " + rs.getString("description"));
                System.out.println("Current value: " + rs.getDouble("current_value"));
                System.out.println("Target value: " + rs.getDouble("target_value"));
                System.out.println("Active: " + rs.getBoolean("is_active"));
            }

        } catch (Exception e) {
            System.out.println("Error displaying goal: " + e.getMessage());
        }
    }

    public static void displayMemberDetails(int memberId) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            String query = "SELECT * FROM members WHERE member_id = " + memberId;
            ResultSet rs = stmt.executeQuery(query);

            if (rs.next()) {
                System.out.println("\n--- Member Details ---");
                System.out.println("Name: " + rs.getString("full_name"));
                System.out.println("Email: " + rs.getString("email"));
                System.out.println("Phone: " + rs.getString("phone_number"));
                System.out.println("Gender: " + rs.getString("gender"));
                System.out.println("DOB: " + rs.getDate("date_of_birth"));
            }

        } catch (Exception e) {
            System.out.println("Error displaying member: " + e.getMessage());
        }
    }

    public static void displayLatestGoal(int memberId) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            String query = "SELECT * FROM fitness_goals WHERE member_id = " + memberId +
                    " ORDER BY goal_id DESC LIMIT 1";

            ResultSet rs = stmt.executeQuery(query);

            if (rs.next()) {
                System.out.println("\n--- New Fitness Goal ---");
                System.out.println("Goal ID: " + rs.getInt("goal_id"));
                System.out.println("Type: " + rs.getString("goal_type"));
                System.out.println("Description: " + rs.getString("description"));
                System.out.println("Current: " + rs.getDouble("current_value"));
                System.out.println("Target: " + rs.getDouble("target_value"));
                System.out.println("Target Date: " + rs.getDate("target_date"));
            }

        } catch (Exception e) {
            System.out.println("Error fetching new goal: " + e.getMessage());
        }
    }

    public static void displayAllGoalsForMember(int memberId) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            String query = "SELECT goal_id, goal_type, description, current_value, target_value, is_active, target_date " +
                    "FROM fitness_goals WHERE member_id = " + memberId + " ORDER BY goal_id ASC";

            ResultSet rs = stmt.executeQuery(query);

            System.out.println("\n===== Your Fitness Goals =====");

            boolean hasGoals = false;

            while (rs.next()) {
                hasGoals = true;
                System.out.println("------------------------------");
                System.out.println("Goal ID: " + rs.getInt("goal_id"));
                System.out.println("Type: " + rs.getString("goal_type"));
                System.out.println("Description: " + rs.getString("description"));
                System.out.println("Current: " + rs.getDouble("current_value"));
                System.out.println("Target: " + rs.getDouble("target_value"));
                System.out.println("Target Date: " + rs.getDate("target_date"));
                System.out.println("Active: " + rs.getBoolean("is_active"));
            }

            if (!hasGoals) {
                System.out.println("You do not have any fitness goals.");
            }

        } catch (Exception e) {
            System.out.println("Error fetching goals: " + e.getMessage());
        }
    }

    public static void displayLatestHealthMetric(int memberId) {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();

            String query = "SELECT * FROM health_metrics " +
                    "WHERE member_id = " + memberId +
                    " ORDER BY metric_id DESC LIMIT 1";

            ResultSet rs = stmt.executeQuery(query);

            if (rs.next()) {
                System.out.println("\n--- Latest Health Metric Recorded ---");
                System.out.println("Metric ID: " + rs.getInt("metric_id"));
                System.out.println("Height: " + rs.getInt("height") + " cm");
                System.out.println("Weight: " + rs.getInt("weight") + " kg");
                System.out.println("Heart Rate: " + rs.getInt("heart_rate") + " bpm");
                System.out.println("Recorded At: " + rs.getTimestamp("metric_date"));
            } else {
                System.out.println("No health metrics recorded yet.");
            }
        } catch (Exception e) {
            System.out.println("Error displaying health metric: " + e.getMessage());
        }
    }
}