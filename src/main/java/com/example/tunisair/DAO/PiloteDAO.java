package com.example.tunisair.DAO;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.example.tunisair.Model.Pilote;
import com.example.tunisair.Util.ConnexionDB;

public class  PiloteDAO {
    private final Connection conn = ConnexionDB.getInstance();


    public List<Pilote> findAll() throws SQLException {
        List<Pilote> liste = new ArrayList<>();
        String sql = "SELECT * FROM pilote";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Pilote p = new Pilote(
                        rs.getString("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("numero_licence"),
                        rs.getInt("heures_vol"),
                        rs.getDate("date_obtention_licence").toLocalDate()
                );
                // Charger les périodes d'indisponibilité
                p.setBusyPeriods(new VolDAO().getBusyPeriodsForPilote(p.getId()));
                liste.add(p);
            }
        }
        return liste;
    }


    public void create(Pilote p) throws SQLException {
        String sql = "INSERT INTO pilote(nom,prenom,numero_licence,date_obtention_licence,heures_vol) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setString(2, p.getPrenom());
            ps.setString(3, p.getNumeroLicence());
            ps.setDate(4, Date.valueOf(p.getDateObtentionLicence()));
            ps.setInt(5, p.getHeuresVol());
            ps.executeUpdate();
        }
    }


    public void update(Pilote p) throws SQLException {
        String sql = "UPDATE pilote SET nom=?,prenom=?,numero_licence=?,date_obtention_licence=?,heures_vol=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setString(2, p.getPrenom());
            ps.setString(3, p.getNumeroLicence());
            ps.setDate(4, Date.valueOf(p.getDateObtentionLicence()));
            ps.setInt(5, p.getHeuresVol());
            ps.setString(6, p.getId());
            ps.executeUpdate();
        }
    }

    public void delete(String id) throws SQLException {
        String sql = "DELETE FROM pilote WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        }
    }

    public Pilote findById(String id) throws SQLException {
        String sql = "SELECT * FROM pilote WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Pilote p = new Pilote(
                        rs.getString("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("numero_licence"),
                        rs.getInt("heures_vol"),
                        rs.getDate("date_obtention_licence").toLocalDate()
                    );
                    p.setBusyPeriods(new VolDAO().getBusyPeriodsForPilote(p.getId()));
                    return p;
                }
            }
        }
        return null;
    }
}
