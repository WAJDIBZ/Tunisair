package com.example.tunisair.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.example.tunisair.Model.Equipage;
import com.example.tunisair.Model.Personnel;
import com.example.tunisair.Util.ConnexionDB;

public class  EquipageDAO {
    private final Connection conn = ConnexionDB.getInstance();


    public List<Equipage> findAll() throws SQLException {
        List<Equipage> liste = new ArrayList<>();
        String sql = " SELECT * FROM equipage " ;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Equipage eq = new Equipage();
                eq.setId(rs.getString("id"));
                liste.add(eq);
            }
        }
        return liste;
    }


    public List<Personnel> findMembers(String equipageId) throws SQLException {
        List<Personnel> liste = new ArrayList<>();
        String sql =
                "SELECT p.* FROM personnel p " +
                        "JOIN equipage_personnel ep ON p.id = ep.personnel_id " +
                        "WHERE ep.equipage_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, equipageId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Personnel p = new Personnel(
                            rs.getString("id"),
                            rs.getString("nom"),
                            rs.getString("prenom"),
                            rs.getString("type"),
                            rs.getString("langue_parlee"),
                            rs.getBoolean("formation_secours")
                    );
                    liste.add(p);
                }
            }
        }
        return liste;
    }
    public void addMember(String equipageId, String personnelId) throws SQLException
    {
        String sql = "INSERT INTO equipage_personnel(equipage_id, personnel_id) VALUES (?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, equipageId);
            ps.setString(2, personnelId);
            ps.executeUpdate();
        }
    }

    public void removeMember(String equipageId, String personnelId) throws SQLException {
        String sql = "DELETE FROM equipage_personnel WHERE equipage_id=? AND personnel_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, equipageId);
            ps.setString(2, personnelId);
            ps.executeUpdate();
        }
    }
    public void create(Equipage equipage) throws SQLException {
        // On suppose que l’ID est généré automatiquement via un trigger MySQL
        String sql = "INSERT INTO equipage VALUES ()";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        }
    }

    public void delete(String equipageId) throws SQLException {
        String sql = "DELETE FROM equipage WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, equipageId);
            ps.executeUpdate();
        }
    }
    public Equipage findById(String id) throws SQLException {
        String sql = "SELECT * FROM equipage WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Equipage eq = new Equipage();
                    eq.setId(rs.getString("id"));
                    // Optionally load members if needed
                    return eq;
                }
            }
        }
        return null;
    }

}
