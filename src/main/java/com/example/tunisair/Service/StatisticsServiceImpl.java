package com.example.tunisair.Service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.example.tunisair.DAO.AvionDAO;
import com.example.tunisair.DAO.PersonnelDAO;
import com.example.tunisair.DAO.PiloteDAO;
import com.example.tunisair.DAO.VolDAO;
import com.example.tunisair.Model.Avion;
import com.example.tunisair.Model.Personnel;
import com.example.tunisair.Model.Pilote;
import com.example.tunisair.Model.Vol;

public class StatisticsServiceImpl implements StatisticsService {
    private final VolDAO volDAO = new VolDAO();
    private final AvionDAO avionDAO = new AvionDAO();
    private final PiloteDAO piloteDAO = new PiloteDAO();
    private final PersonnelDAO personnelDAO = new PersonnelDAO();

    @Override
    public List<Map<String, Object>> getVolsParJour(LocalDate start, LocalDate end) {
        List<Vol> vols = volDAO.findAll();
        Map<LocalDate, Long> countByDay = vols.stream()
            .filter(v -> !v.getDateDepart().toLocalDate().isBefore(start) && !v.getDateDepart().toLocalDate().isAfter(end))
            .collect(Collectors.groupingBy(v -> v.getDateDepart().toLocalDate(), Collectors.counting()));
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate d = start;
        while (!d.isAfter(end)) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("date", d.format(java.time.format.DateTimeFormatter.ISO_DATE));
            entry.put("count", countByDay.getOrDefault(d, 0L));
            result.add(entry);
            d = d.plusDays(1);
        }
        return result;
    }

    @Override
    public double getTauxOccupation(LocalDate start, LocalDate end) {
        List<Vol> vols = volDAO.findAll();
        List<Avion> avions;
        try { avions = avionDAO.findAll(); } catch (Exception e) { return 0.0; }
        System.out.println("[DEBUG] Avions loaded for getTauxOccupation: " + avions.size());
        avions.forEach(a -> System.out.println("  - " + a.getModele() + " | Capacité: " + a.getCapacite()));
        int totalCapacite = avions.stream().mapToInt(Avion::getCapacite).sum();
        long volsCount = vols.stream()
            .filter(v -> !v.getDateDepart().toLocalDate().isBefore(start) && !v.getDateDepart().toLocalDate().isAfter(end))
            .count();
        System.out.println("[DEBUG] Vols count in range for getTauxOccupation: " + volsCount);
        if (totalCapacite == 0) return 0.0;
        return Math.round((volsCount * 100.0 / totalCapacite) * 10.0) / 10.0;
    }

    @Override
    public List<Map<String, Object>> getTopDestinations(LocalDate start, LocalDate end, int topN) {
        List<Vol> vols = volDAO.findAll();
        System.out.println("[DEBUG] Vols loaded for getTopDestinations: " + vols.size());
        vols.forEach(v -> System.out.println("  - " + v.getDestination() + " | " + v.getDateDepart()));
        Map<String, Long> destCount = vols.stream()
            .filter(v -> v.getDestination() != null && !v.getDestination().isEmpty())
            .filter(v -> !v.getDateDepart().toLocalDate().isBefore(start) && !v.getDateDepart().toLocalDate().isAfter(end))
            .collect(Collectors.groupingBy(Vol::getDestination, Collectors.counting()));
        return destCount.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(topN)
            .map(e -> {
                Map<String, Object> m = new HashMap<>();
                m.put("destination", e.getKey());
                m.put("count", e.getValue());
                return m;
            })
            .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getPersonnelTypeDistribution() {
        List<Personnel> pers;
        try { pers = personnelDAO.findAll(); } catch (SQLException e) { return List.of(); }
        Map<String, Long> typeCount = pers.stream()
            .filter(Personnel::isActive)
            .collect(Collectors.groupingBy(Personnel::getType, Collectors.counting()));
        return typeCount.entrySet().stream()
            .map(e -> {
                Map<String, Object> m = new HashMap<>();
                m.put("type", e.getKey());
                m.put("count", e.getValue());
                return m;
            })
            .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getHeuresVolPilotes(LocalDate start, LocalDate end, int topN) {
        List<Vol> vols = volDAO.findAll();
        List<Pilote> pilotes;
        try { pilotes = piloteDAO.findAll(); } catch (SQLException e) { return List.of(); }
        Map<String, Integer> heuresByPilote = new HashMap<>();
        for (Pilote p : pilotes) {
            int heures = vols.stream()
                .filter(v -> v.getPilote() != null && v.getPilote().getId().equals(p.getId()))
                .filter(v -> !v.getDateDepart().toLocalDate().isBefore(start) && !v.getDateDepart().toLocalDate().isAfter(end))
                .mapToInt(Vol::getHeuresVol)
                .sum();
            heuresByPilote.put(p.getNom() + " " + p.getPrenom(), heures);
        }
        return heuresByPilote.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(topN)
            .map(e -> {
                Map<String, Object> m = new HashMap<>();
                m.put("pilot", e.getKey());
                m.put("hours", e.getValue());
                return m;
            })
            .collect(Collectors.toList());
    }

    // Advanced: Vols par avion (pie chart)
    @Override
    public List<Map<String, Object>> getVolsParAvion(LocalDate start, LocalDate end, int topN) {
        List<Vol> vols = volDAO.findAll();
        System.out.println("[DEBUG] Vols loaded for getVolsParAvion: " + vols.size());
        vols.forEach(v -> System.out.println("  - Avion: " + (v.getAvion() != null ? v.getAvion().getModele() : "null") + " | " + v.getDateDepart()));
        Map<String, Long> avionCount = vols.stream()
            .filter(v -> v.getAvion() != null && v.getAvion().getModele() != null && !v.getAvion().getModele().isEmpty())
            .filter(v -> !v.getDateDepart().toLocalDate().isBefore(start) && !v.getDateDepart().toLocalDate().isAfter(end))
            .collect(Collectors.groupingBy(v -> v.getAvion().getModele(), Collectors.counting()));
        return avionCount.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(topN)
            .map(e -> {
                Map<String, Object> m = new HashMap<>();
                m.put("avion", e.getKey());
                m.put("count", e.getValue());
                return m;
            })
            .collect(Collectors.toList());
    }

    // Advanced: Moyenne passagers par vol (gauge)
    @Override
    public double getMoyennePassagersParVol(LocalDate start, LocalDate end) {
        List<Vol> vols = volDAO.findAll();
        System.out.println("[DEBUG] Vols loaded for getMoyennePassagersParVol: " + vols.size());
        vols.forEach(v -> System.out.println("  - Passengers: " + v.getPassengers() + " | " + v.getDateDepart()));
        List<Vol> filtered = vols.stream()
            .filter(v -> v.getPassengers() > 0)
            .filter(v -> !v.getDateDepart().toLocalDate().isBefore(start) && !v.getDateDepart().toLocalDate().isAfter(end))
            .collect(Collectors.toList());
        if (filtered.isEmpty()) return 0.0;
        double sum = filtered.stream().mapToInt(Vol::getPassengers).sum();
        return Math.round((sum / filtered.size()) * 10.0) / 10.0;
    }

    // Advanced: Vols annulés (bar chart)
    @Override
    public List<Map<String, Object>> getVolsAnnulesParJour(LocalDate start, LocalDate end) {
        List<Vol> vols = volDAO.findAll();
        Map<LocalDate, Long> annulesByDay = vols.stream()
            .filter(v -> v.getStatut() != null && v.getStatut().equalsIgnoreCase("ANNULE"))
            .filter(v -> !v.getDateDepart().toLocalDate().isBefore(start) && !v.getDateDepart().toLocalDate().isAfter(end))
            .collect(Collectors.groupingBy(v -> v.getDateDepart().toLocalDate(), Collectors.counting()));
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate d = start;
        while (!d.isAfter(end)) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("date", d.format(java.time.format.DateTimeFormatter.ISO_DATE));
            entry.put("count", annulesByDay.getOrDefault(d, 0L));
            result.add(entry);
            d = d.plusDays(1);
        }
        return result;
    }
}
