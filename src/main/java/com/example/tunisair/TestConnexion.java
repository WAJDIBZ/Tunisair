package com.example.tunisair;

import com.example.tunisair.Util.ConnexionDB;

import java.sql.Connection;

public class TestConnexion {
    public static void main(String[] args) {
        Connection conn = ConnexionDB.getInstance();
        if (conn != null) {
            System.out.println(" Connexion OK !");
        } else {
            System.out.println(" Connexion échouée.");
        }
    }
}
