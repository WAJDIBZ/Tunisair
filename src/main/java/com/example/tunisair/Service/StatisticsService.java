package com.example.tunisair.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StatisticsService {
    List<Map<String, Object>> getVolsParJour(LocalDate start, LocalDate end);
    double getTauxOccupation(LocalDate start, LocalDate end);
    List<Map<String, Object>> getTopDestinations(LocalDate start, LocalDate end, int topN);
    List<Map<String, Object>> getPersonnelTypeDistribution();
    List<Map<String, Object>> getHeuresVolPilotes(LocalDate start, LocalDate end, int topN);
    List<Map<String, Object>> getVolsParAvion(LocalDate start, LocalDate end, int topN);
    double getMoyennePassagersParVol(LocalDate start, LocalDate end);
    List<Map<String, Object>> getVolsAnnulesParJour(LocalDate start, LocalDate end);
}
