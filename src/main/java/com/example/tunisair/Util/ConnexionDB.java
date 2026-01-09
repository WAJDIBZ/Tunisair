package com.example.tunisair.Util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnexionDB {
    private static final String URL = "jdbc:mysql://localhost:3306/tunisairdb";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static Connection connection;

    private ConnexionDB() {}

    public static Connection getInstance() {
        if (connection == null) {
            try {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println(" Connexion établie avec succès !");
            } catch (SQLException e) {
                System.err.println(" Échec de la connexion : " + e.getMessage());
            }
        }
        return connection;
    }
}
