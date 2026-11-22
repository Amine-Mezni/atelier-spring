package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.util.List;

public interface IVehiculeService {
    Vehicule ajouterVehicule(Vehicule vehicule);
    List<Vehicule> getAllVehicules();
    Vehicule getVehiculeById(Long idVehicule);
    Vehicule modifierVehicule(Long idVehicule, Vehicule vehicule);
    void supprimerVehicule(Long idVehicule);
    List<Vehicule> getVehiculesDisponibles();
    List<Vehicule> getVehiculesParCategorie(CategorieVehicule categorie);
    List<Vehicule> getVehiculesParAgence(Long idAgence);
    double calculerTarif(Long idVehicule, int jours, String typePolitique);

    // --- Atelier Affectation / Désaffectation (Week 8) ---
    Vehicule affecterVehicule(Long idVehicule, Long idAgence);
    Vehicule desaffecterVehicule(Long idVehicule);
    Vehicule affecterEquipement(Long idVehicule, Long idEquipement);
    Vehicule desaffecterEquipement(Long idVehicule, Long idEquipement);
}
