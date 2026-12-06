package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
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

    // --- Atelier Keyword (Week 9) ---
    List<Vehicule> getVehiculesParMarque(String marque);
    List<Vehicule> rechercherParMarqueContenant(String marque);
    List<Vehicule> rechercherParModeleCommencantPar(String prefix);
    List<Vehicule> rechercherTarifSuperieurA(BigDecimal tarif);
    List<Vehicule> rechercherTarifInferieurA(BigDecimal tarif);
    List<Vehicule> rechercherTarifSuperieurOuEgalA(BigDecimal tarif);
    List<Vehicule> rechercherParMarqueEtDisponibles(String marque);
    List<Vehicule> rechercherParDeuxCategories(CategorieVehicule categorie1, CategorieVehicule categorie2);
    List<Vehicule> rechercherParMarqueEtTarifInferieurA(String marque, BigDecimal tarif);
    List<Vehicule> getVehiculesDisponiblesTriesCroissant();
    List<Vehicule> getVehiculesTriesDecroissant();

    // --- Atelier JPQL (Week 10) ---
    List<Vehicule> getVehiculesByAgenceJPQL(Long idAgence);
}
