package com.example.tunisair.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.example.tunisair.Model.Avion;
import com.example.tunisair.Util.ConnexionDB;

public class  AvionDAO {
    private final Connection conn = ConnexionDB.getInstance();


    public void create(Avion avion) throws Exception {
        String sql = "INSERT INTO avion (immatriculation, marque, modele, capacite, statut, image) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, avion.getImmatriculation());
            ps.setString(2, avion.getMarque());
            ps.setString(3, avion.getModele());
            ps.setInt(4, avion.getCapacite());
            ps.setString(5, avion.getStatut());
            ps.setString(6, "image.jpg"); // Always set to image.jpg
            ps.executeUpdate();

            // Récupérer l'ID généré automatiquement par le trigger (si nécessaire)
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                avion.setId(rs.getString(1));
            } else {
                // alternative : chercher par immatriculation (si ID auto-généré dans trigger)
                avion.setId(getIdByImmatriculation(avion.getImmatriculation()));
            }
            avion.setImage("image.jpg");
        }
    }

    private String getIdByImmatriculation(String immat) throws SQLException {
        String sql = "SELECT id FROM avion WHERE immatriculation = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, immat);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("id");
        }
        return null;
    }


    public void update(Avion avion) throws Exception {
        String sql = "UPDATE avion SET immatriculation = ?, marque = ?, modele = ?, capacite = ?, statut = ?, image = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, avion.getImmatriculation());
            ps.setString(2, avion.getMarque());
            ps.setString(3, avion.getModele());
            ps.setInt(4, avion.getCapacite());
            ps.setString(5, avion.getStatut());
            ps.setString(6, "image.jpg"); // Always set to image.jpg
            ps.setString(7, avion.getId());
            ps.executeUpdate();
            avion.setImage("image.jpg");
        }
    }


    public void delete(String id) throws Exception {
        String sql = "DELETE FROM avion WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        }
    }


    public List<Avion> findAll() throws Exception {
        List<Avion> list = new ArrayList<>();
        String sql = "SELECT * FROM avion ORDER BY id";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Avion a = new Avion();
                a.setId(rs.getString("id"));
                a.setImmatriculation(rs.getString("immatriculation"));
                a.setMarque(rs.getString("marque"));
                a.setModele(rs.getString("modele"));
                a.setCapacite(rs.getInt("capacite"));
                a.setStatut(rs.getString("statut"));
                a.setImage(rs.getString("image"));
                list.add(a);
            }
        }
        return list;
    }


    public Avion findById(String id) throws Exception {
        String sql = "SELECT * FROM avion WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Avion a = new Avion();
                a.setId(rs.getString("id"));
                a.setImmatriculation(rs.getString("immatriculation"));
                a.setMarque(rs.getString("marque"));
                a.setModele(rs.getString("modele"));
                a.setCapacite(rs.getInt("capacite"));
                a.setStatut(rs.getString("statut"));
                a.setImage(rs.getString("image"));
                return a;
            }
        }
        return null;
    }
}
