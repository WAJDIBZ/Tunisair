package com.example.tunisair.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.example.tunisair.Model.Equipage;
import com.example.tunisair.Model.Personnel;
import com.example.tunisair.Model.Vol;
import com.example.tunisair.Util.ConnexionDB;

public class VolDAO {
    private final AvionDAO avionDAO = new AvionDAO();
    private final PiloteDAO piloteDAO = new PiloteDAO();

    public List<Vol> findAll() {
        List<Vol> vols = new ArrayList<>();
        String sql = "SELECT * FROM vol ORDER BY date_depart DESC";
        Connection conn = ConnexionDB.getInstance();
        try (
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            EquipageDAO equipageDAO = new EquipageDAO();
            int count = 0;
            while (rs.next()) {
                Vol v = new Vol();
                v.setId(rs.getString("id"));
                v.setCode(rs.getString("code"));
                v.setOrigine(rs.getString("origine"));
                v.setDestination(rs.getString("destination"));
                v.setDateDepart(rs.getTimestamp("date_depart").toLocalDateTime());
                v.setDateArrivee(rs.getTimestamp("date_arrivee").toLocalDateTime());
                v.setPassengers(rs.getInt("passengers"));
                // Populate statut and heuresVol if columns exist
                try { v.setStatut(rs.getString("statut")); } catch (SQLException | NullPointerException ignored) {}
                try { v.setHeuresVol(rs.getInt("heures_vol")); } catch (SQLException | NullPointerException ignored) {}
                // Relations
                String avionId = rs.getString("avion_id");
                if (avionId != null) {
                    try {
                        v.setAvion(avionDAO.findById(avionId));
                    } catch (Exception ex) {
                        v.setAvion(null);
                    }
                }
                String piloteId = rs.getString("pilote_id");
                if (piloteId != null) {
                    try {
                        v.setPilote(piloteDAO.findById(piloteId));
                    } catch (Exception ex) {
                        v.setPilote(null);
                    }
                }
                String pilote2Id = rs.getString("pilote2_id");
                if (pilote2Id != null) {
                    try {
                        v.setPilote2(piloteDAO.findById(pilote2Id));
                    } catch (Exception ex) {
                        v.setPilote2(null);
                    }
                }
                String equipageId = rs.getString("equipage_id");
                if (equipageId != null) {
                    Equipage eq = equipageDAO.findById(equipageId);
                    if (eq != null) eq.setPersonnel(equipageDAO.findMembers(equipageId));
                    v.setEquipage(eq);
                }
                vols.add(v);
                count++;
            }
            System.out.println("[DEBUG] VolDAO.findAll loaded vols: " + count);
        } catch (SQLException | NullPointerException e) {
            System.err.println("[ERROR] VolDAO.findAll: " + e.getMessage());
            e.printStackTrace();
        }
        return vols;
    }

    public void create(Vol vol) {
        Connection conn = ConnexionDB.getInstance();
        try {
            // 0. Generate unique string ID for vol (V + zero-padded max+1)
            String getMaxIdSql = "SELECT MAX(CAST(SUBSTRING(id, 2) AS UNSIGNED)) FROM vol WHERE id LIKE 'V%'";
            Statement maxIdStmt = conn.createStatement();
            ResultSet maxIdRs = maxIdStmt.executeQuery(getMaxIdSql);
            int nextVolIdNum = 1;
            if (maxIdRs.next() && maxIdRs.getObject(1) != null) {
                nextVolIdNum = maxIdRs.getInt(1) + 1;
            }
            String volId = String.format("V%04d", nextVolIdNum);
            vol.setId(volId);

            // Ensure vol code is not null and unique (V + max number + 1)
            if (vol.getCode() == null || vol.getCode().trim().isEmpty()) {
                String getMaxCodeSql = "SELECT MAX(CAST(SUBSTRING(code, 2) AS UNSIGNED)) FROM vol WHERE code LIKE 'V%'";
                Statement maxCodeStmt = conn.createStatement();
                ResultSet maxCodeRs = maxCodeStmt.executeQuery(getMaxCodeSql);
                int nextCodeNum = 1;
                if (maxCodeRs.next() && maxCodeRs.getObject(1) != null) {
                    nextCodeNum = maxCodeRs.getInt(1) + 1;
                }
                String code = "V" + nextCodeNum;
                vol.setCode(code);
            }
            // 1. Créer l'équipage (generate string ID in Java: EQ + max number + 1)
            String getMaxEquipageIdSql = "SELECT MAX(CAST(SUBSTRING(id, 3) AS UNSIGNED)) FROM equipage";
            Statement maxEquipageIdStmt = conn.createStatement();
            ResultSet maxEquipageIdRs = maxEquipageIdStmt.executeQuery(getMaxEquipageIdSql);
            int nextNum = 1;
            if (maxEquipageIdRs.next() && maxEquipageIdRs.getObject(1) != null) {
                nextNum = maxEquipageIdRs.getInt(1) + 1;
            }
            String equipageId = String.format("EQ%04d", nextNum);
            if (equipageId == null) throw new IllegalStateException("equipageId is null!");
            System.out.println("equipageId to insert: " + equipageId);
            String equipageSql = "INSERT INTO equipage (id) VALUES (?)";
            PreparedStatement equipageStmt = conn.prepareStatement(equipageSql);
            equipageStmt.setString(1, equipageId);
            equipageStmt.executeUpdate();
            System.out.println("Java-generated equipageId: " + equipageId);
            // If not autocommit, commit after insert
            if (!conn.getAutoCommit()) conn.commit();
            // 2. Lier le personnel à l'équipage (avoid duplicates)
            String persSql = "INSERT INTO equipage_personnel (equipage_id, personnel_id) VALUES (?, ?)";
            PreparedStatement persStmt = conn.prepareStatement(persSql);
            java.util.Set<String> uniquePersonnel = new java.util.HashSet<>();
            for (Personnel p : vol.getEquipage().getPersonnel()) {
                if (uniquePersonnel.add(p.getId())) {
                    persStmt.setString(1, equipageId);
                    persStmt.setString(2, p.getId());
                    persStmt.addBatch();
                }
            }
            persStmt.executeBatch();
            // 3. Créer le vol (now with id, pilote2_id, passengers)
            String sql = "INSERT INTO vol (id, code, origine, destination, date_depart, date_arrivee, avion_id, equipage_id, pilote_id, pilote2_id, passengers) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, vol.getId());
            ps.setString(2, vol.getCode());
            ps.setString(3, vol.getOrigine());
            ps.setString(4, vol.getDestination());
            ps.setTimestamp(5, Timestamp.valueOf(vol.getDateDepart()));
            ps.setTimestamp(6, Timestamp.valueOf(vol.getDateArrivee()));
            ps.setString(7, vol.getAvion().getId());
            ps.setString(8, equipageId);
            ps.setString(9, vol.getPilote().getId());
            ps.setString(10, vol.getPilote2() != null ? vol.getPilote2().getId() : null);
            ps.setInt(11, vol.getPassengers());
            ps.executeUpdate();

            // 4. Ajouter les périodes d'indisponibilité pour les pilotes
            String insertPiloteBusy = "INSERT INTO pilote_busy_period (pilote_id, start_time, end_time) VALUES (?, ?, ?)";
            PreparedStatement piloteBusyStmt = conn.prepareStatement(insertPiloteBusy);
            // Pilote principal
            piloteBusyStmt.setString(1, vol.getPilote().getId());
            piloteBusyStmt.setTimestamp(2, Timestamp.valueOf(vol.getDateDepart()));
            piloteBusyStmt.setTimestamp(3, Timestamp.valueOf(vol.getDateArrivee()));
            piloteBusyStmt.addBatch();
            // Pilote secondaire (si présent)
            if (vol.getPilote2() != null) {
                piloteBusyStmt.setString(1, vol.getPilote2().getId());
                piloteBusyStmt.setTimestamp(2, Timestamp.valueOf(vol.getDateDepart()));
                piloteBusyStmt.setTimestamp(3, Timestamp.valueOf(vol.getDateArrivee()));
                piloteBusyStmt.addBatch();
            }
            piloteBusyStmt.executeBatch();

            // 5. Ajouter les périodes d'indisponibilité pour le personnel
            String insertPersonnelBusy = "INSERT INTO personnel_busy_period (personnel_id, start_time, end_time) VALUES (?, ?, ?)";
            PreparedStatement personnelBusyStmt = conn.prepareStatement(insertPersonnelBusy);
            for (Personnel p : vol.getEquipage().getPersonnel()) {
                personnelBusyStmt.setString(1, p.getId());
                personnelBusyStmt.setTimestamp(2, Timestamp.valueOf(vol.getDateDepart()));
                personnelBusyStmt.setTimestamp(3, Timestamp.valueOf(vol.getDateArrivee()));
                personnelBusyStmt.addBatch();
            }
            personnelBusyStmt.executeBatch();
        } catch (SQLException | NullPointerException e) {
            throw new RuntimeException(e);
        }
    }
    public Vol findById(int id) {
        String sql = "SELECT * FROM vol WHERE id = ?";
        try (Connection conn = ConnexionDB.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, String.format("V%04d", id));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Vol v = new Vol();
                v.setId(rs.getString("id"));
                v.setCode(rs.getString("code"));
                v.setOrigine(rs.getString("origine"));
                v.setDestination(rs.getString("destination"));
                v.setDateDepart(rs.getTimestamp("date_depart").toLocalDateTime());
                v.setDateArrivee(rs.getTimestamp("date_arrivee").toLocalDateTime());
                v.setPassengers(rs.getInt("passengers"));
                v.setStatut(rs.getString("statut"));
                v.setHeuresVol(rs.getInt("heures_vol"));
                // Relations (see findAll)
                String avionId = rs.getString("avion_id");
                if (avionId != null) {
                    try {
                        v.setAvion(avionDAO.findById(avionId));
                    } catch (Exception ex) {
                        v.setAvion(null);
                    }
                }
                String piloteId = rs.getString("pilote_id");
                if (piloteId != null) {
                    try {
                        v.setPilote(piloteDAO.findById(piloteId));
                    } catch (Exception ex) {
                        v.setPilote(null);
                    }
                }
                String pilote2Id = rs.getString("pilote2_id");
                if (pilote2Id != null) {
                    try {
                        v.setPilote2(piloteDAO.findById(pilote2Id));
                    } catch (Exception ex) {
                        v.setPilote2(null);
                    }
                }
                String equipageId = rs.getString("equipage_id");
                if (equipageId != null) {
                    EquipageDAO equipageDAO = new EquipageDAO();
                    Equipage eq = equipageDAO.findById(equipageId);
                    if (eq != null) eq.setPersonnel(equipageDAO.findMembers(equipageId));
                    v.setEquipage(eq);
                }
                return v;
            }
        } catch (SQLException | NullPointerException e) {
            // TODO: handle exception
        }
        return null;
    }

    public void update(Vol vol) {
        String sql = "UPDATE vol SET code=?, origine=?, destination=?, date_depart=?, date_arrivee=?, avion_id=?, equipage_id=?, pilote_id=?, pilote2_id=?, passengers=?, statut=?, heures_vol=? WHERE id=?";
        try (Connection conn = ConnexionDB.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vol.getCode());
            ps.setString(2, vol.getOrigine());
            ps.setString(3, vol.getDestination());
            ps.setTimestamp(4, Timestamp.valueOf(vol.getDateDepart()));
            ps.setTimestamp(5, Timestamp.valueOf(vol.getDateArrivee()));
            ps.setString(6, vol.getAvion() != null ? vol.getAvion().getId() : null);
            ps.setString(7, vol.getEquipage() != null ? vol.getEquipage().getId() : null);
            ps.setString(8, vol.getPilote() != null ? vol.getPilote().getId() : null);
            ps.setString(9, vol.getPilote2() != null ? vol.getPilote2().getId() : null);
            ps.setInt(10, vol.getPassengers());
            ps.setString(11, vol.getStatut());
            ps.setInt(12, vol.getHeuresVol());
            ps.setString(13, vol.getId());
            ps.executeUpdate();
        } catch (SQLException | NullPointerException e) {
            // TODO: handle exception
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM vol WHERE id = ?";
        try (Connection conn = ConnexionDB.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, String.format("V%04d", id));
            ps.executeUpdate();
        } catch (SQLException | NullPointerException e) {
            // TODO: handle exception
        }
    }
    public List<javafx.util.Pair<java.time.LocalDateTime, java.time.LocalDateTime>> getBusyPeriodsForPilote(String piloteId) throws SQLException {
        List<javafx.util.Pair<java.time.LocalDateTime, java.time.LocalDateTime>> busy = new java.util.ArrayList<>();
        String sql = "SELECT start_time, end_time FROM pilote_busy_period WHERE pilote_id = ?";
        try (PreparedStatement ps = ConnexionDB.getInstance().prepareStatement(sql)) {
            ps.setString(1, piloteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    busy.add(new javafx.util.Pair<>(
                        rs.getTimestamp("start_time").toLocalDateTime(),
                        rs.getTimestamp("end_time").toLocalDateTime()
                    ));
                }
            }
        }
        return busy;
    }

    public List<javafx.util.Pair<java.time.LocalDateTime, java.time.LocalDateTime>> getBusyPeriodsForPersonnel(String personnelId) throws SQLException {
        List<javafx.util.Pair<java.time.LocalDateTime, java.time.LocalDateTime>> busy = new java.util.ArrayList<>();
        String sql = "SELECT start_time, end_time FROM personnel_busy_period WHERE personnel_id = ?";
        PreparedStatement ps = ConnexionDB.getInstance().prepareStatement(sql);
        try {
            ps.setString(1, personnelId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    busy.add(new javafx.util.Pair<>(
                        rs.getTimestamp("start_time").toLocalDateTime(),
                        rs.getTimestamp("end_time").toLocalDateTime()
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("[ERROR] Error fetching busy periods for personnel: " + e.getMessage());
            e.printStackTrace();
        } finally {
            ps.close();
        }
        return busy;
    }
}
