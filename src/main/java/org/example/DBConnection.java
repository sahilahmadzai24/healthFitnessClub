package org.example;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    //URL - tells JDBC where PostgreSQL database is running
    private static final String URL = "jdbc:postgresql://localhost:5432/HealthandFitnessClub";

    //USER - PostgreSQL username
    private static final String USER = "postgres";

    //PASSWORD - PostgreSQL password
    private static final String PASSWORD = "postgres";

    //returns a Connection object that other classes can use
    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
