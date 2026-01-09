package com.example.tunisair.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.example.tunisair.Model.Personnel;
import com.example.tunisair.Util.ConnexionDB;

public class PersonnelDAO {

    private final Connection conn = ConnexionDB.getInstance();


    public List<Personnel> findAll() throws SQLException {
        List<Personnel> list = new ArrayList<>();
        String sql = "SELECT * FROM personnel";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Personnel p = new Personnel(
                        rs.getString("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("type"),
                        rs.getString("langue_parlee"),
                        rs.getBoolean("formation_secours")
                );
                // Charger les périodes d'indisponibilité
                p.setBusyPeriods(new VolDAO().getBusyPeriodsForPersonnel(p.getId()));
                list.add(p);
            }
        }
        return list;
    }


    public Personnel findById(String id) throws SQLException {
        String sql = "SELECT * FROM personnel WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Personnel(
                            rs.getString("id"),
                            rs.getString("nom"),
                            rs.getString("prenom"),
                            rs.getString("type"),
                            rs.getString("langue_parlee"),
                            rs.getBoolean("formation_secours")
                    );
                }
            }
        }
        return null;
    }


    public void create(Personnel p) throws SQLException {
        String sql = "INSERT INTO personnel(nom, prenom, type, langue_parlee, formation_secours) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setString(2, p.getPrenom());
            ps.setString(3, p.getType());
            ps.setString(4, p.getLangueParlee());
            ps.setBoolean(5, p.getFormationSecours());
            ps.executeUpdate();
        }
    }

    public void update(Personnel p) throws SQLException {
        String sql = "UPDATE personnel SET nom=?, prenom=?, type=?, langue_parlee=?, formation_secours=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setString(2, p.getPrenom());
            ps.setString(3, p.getType());
            ps.setString(4, p.getLangueParlee());
            ps.setBoolean(5, p.getFormationSecours());
            ps.setString(6, p.getId());
            ps.executeUpdate();
        }
    }


    public void delete(String id) throws SQLException {
        String sql = "DELETE FROM personnel WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        }
    }
}
