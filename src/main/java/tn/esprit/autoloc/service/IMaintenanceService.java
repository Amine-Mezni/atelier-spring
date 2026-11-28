package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Maintenance;

import java.time.LocalDate;
import java.util.List;

public interface IMaintenanceService {
    Maintenance planifierMaintenance(Maintenance maintenance);
    List<Maintenance> getAllMaintenances();
    Maintenance getMaintenanceById(Long idMaintenance);
    Maintenance modifierMaintenance(Long idMaintenance, Maintenance maintenance);
    void supprimerMaintenance(Long idMaintenance);
    List<Maintenance> getMaintenancesParVehicule(Long idVehicule);

    // --- Atelier Keyword (Week 9) ---
    List<Maintenance> rechercherMaintenancesDateFinEntre(LocalDate dateDebut, LocalDate dateFin);
    List<Maintenance> getMaintenancesEnCours();
}
