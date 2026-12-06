package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.AgenceRepository;
import tn.esprit.autoloc.repository.EquipementRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;
import tn.esprit.autoloc.service.journalisation.JournalisationService;
import tn.esprit.autoloc.service.tarification.TarificationService;
import tn.esprit.autoloc.service.validation.VehiculeValidator;
import tn.esprit.autoloc.web.exception.ResourceNotFoundException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Service métier pour la gestion des véhicules.
 * Refactorisé pour respecter :
 * - SRP : délégation de la validation à VehiculeValidator et des logs à JournalisationService
 * - DIP : dépendance vers des interfaces / contrats injectés par constructeur
 * - OCP / Strategy : délégation du calcul tarifaire à TarificationService
 */
@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private static final String VEHICULE_NOT_FOUND = "Véhicule non trouvé avec l'identifiant : ";
    private static final String AGENCE_NOT_FOUND = "Agence non trouvée avec l'identifiant : ";
    private static final String EQUIPEMENT_NOT_FOUND = "Équipement non trouvé avec l'identifiant : ";
    private static final String ENTITE_VEHICULE = "Vehicule";

    private final VehiculeRepository vehiculeRepository;
    private final AgenceRepository agenceRepository;
    private final EquipementRepository equipementRepository;
    private final VehiculeValidator vehiculeValidator;
    private final JournalisationService journalisationService;
    private final TarificationService tarificationService;

    @Override
    public Vehicule ajouterVehicule(Vehicule vehicule) {
        vehiculeValidator.valider(vehicule);
        journalisationService.journaliserAction("AJOUT", ENTITE_VEHICULE, vehicule.getImmatriculation());
        return vehiculeRepository.save(vehicule);
    }

    @Override
    public List<Vehicule> getAllVehicules() {
        return vehiculeRepository.findAll();
    }

    @Override
    public Vehicule getVehiculeById(Long idVehicule) {
        return vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException(VEHICULE_NOT_FOUND + idVehicule));
    }

    @Override
    public Vehicule modifierVehicule(Long idVehicule, Vehicule vehicule) {
        vehiculeValidator.valider(vehicule);
        Vehicule existant = getVehiculeById(idVehicule);
        existant.setImmatriculation(vehicule.getImmatriculation());
        existant.setMarque(vehicule.getMarque());
        existant.setModele(vehicule.getModele());
        existant.setCategorie(vehicule.getCategorie());
        existant.setTarifJournalier(vehicule.getTarifJournalier());
        existant.setStatut(vehicule.getStatut());
        if (vehicule.getAgence() != null) {
            existant.setAgence(vehicule.getAgence());
        }
        if (vehicule.getEquipements() != null) {
            existant.setEquipements(vehicule.getEquipements());
        }
        journalisationService.journaliserAction("MODIFICATION", ENTITE_VEHICULE, idVehicule);
        return vehiculeRepository.save(existant);
    }

    @Override
    public void supprimerVehicule(Long idVehicule) {
        if (!vehiculeRepository.existsById(idVehicule)) {
            throw new ResourceNotFoundException("Impossible de supprimer : " + VEHICULE_NOT_FOUND + idVehicule);
        }
        journalisationService.journaliserAction("SUPPRESSION", ENTITE_VEHICULE, idVehicule);
        vehiculeRepository.deleteById(idVehicule);
    }

    @Override
    public List<Vehicule> getVehiculesDisponibles() {
        return vehiculeRepository.findByStatut(StatutVehicule.DISPONIBLE);
    }

    @Override
    public List<Vehicule> getVehiculesParCategorie(CategorieVehicule categorie) {
        return vehiculeRepository.findByCategorie(categorie);
    }

    @Override
    public List<Vehicule> getVehiculesParAgence(Long idAgence) {
        return vehiculeRepository.findByAgenceIdAgence(idAgence);
    }

    @Override
    public double calculerTarif(Long idVehicule, int jours, String typePolitique) {
        Vehicule vehicule = getVehiculeById(idVehicule);
        return tarificationService.calculerPrix(typePolitique, vehicule.getTarifJournalier().doubleValue(), jours);
    }

    // --- Atelier Affectation / Désaffectation (Week 8) ---

    @Override
    @Transactional
    public Vehicule affecterVehicule(Long idVehicule, Long idAgence) {
        Vehicule vehicule = getVehiculeById(idVehicule);
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException(AGENCE_NOT_FOUND + idAgence));
        vehicule.setAgence(agence);
        journalisationService.journaliserAction("AFFECTATION_AGENCE", ENTITE_VEHICULE, idVehicule + " -> Agence " + idAgence);
        return vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional
    public Vehicule desaffecterVehicule(Long idVehicule) {
        Vehicule vehicule = getVehiculeById(idVehicule);
        vehicule.setAgence(null);
        journalisationService.journaliserAction("DESAFFECTATION_AGENCE", ENTITE_VEHICULE, idVehicule);
        return vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional
    public Vehicule affecterEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = getVehiculeById(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException(EQUIPEMENT_NOT_FOUND + idEquipement));
        if (vehicule.getEquipements() == null) {
            vehicule.setEquipements(new ArrayList<>());
        }
        boolean dejaAffecte = vehicule.getEquipements().stream()
                .anyMatch(e -> e.getIdEquipement().equals(idEquipement));
        if (!dejaAffecte) {
            vehicule.getEquipements().add(equipement);
        }
        journalisationService.journaliserAction("AFFECTATION_EQUIPEMENT", ENTITE_VEHICULE, idVehicule + " + Equipement " + idEquipement);
        return vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional
    public Vehicule desaffecterEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = getVehiculeById(idVehicule);
        if (!equipementRepository.existsById(idEquipement)) {
            throw new ResourceNotFoundException(EQUIPEMENT_NOT_FOUND + idEquipement);
        }
        if (vehicule.getEquipements() != null) {
            vehicule.getEquipements().removeIf(e -> e.getIdEquipement().equals(idEquipement));
        }
        journalisationService.journaliserAction("DESAFFECTATION_EQUIPEMENT", ENTITE_VEHICULE, idVehicule + " - Equipement " + idEquipement);
        return vehiculeRepository.save(vehicule);
    }

    // --- Atelier Keyword (Week 9) ---

    @Override
    public List<Vehicule> getVehiculesParMarque(String marque) {
        return vehiculeRepository.findByMarqueIgnoreCase(marque);
    }

    @Override
    public List<Vehicule> rechercherParMarqueContenant(String marque) {
        return vehiculeRepository.findByMarqueContainingIgnoreCase(marque);
    }

    @Override
    public List<Vehicule> rechercherParModeleCommencantPar(String prefix) {
        return vehiculeRepository.findByModeleStartingWithIgnoreCase(prefix);
    }

    @Override
    public List<Vehicule> rechercherTarifSuperieurA(BigDecimal tarif) {
        return vehiculeRepository.findByTarifJournalierGreaterThan(tarif);
    }

    @Override
    public List<Vehicule> rechercherTarifInferieurA(BigDecimal tarif) {
        return vehiculeRepository.findByTarifJournalierLessThan(tarif);
    }

    @Override
    public List<Vehicule> rechercherTarifSuperieurOuEgalA(BigDecimal tarif) {
        return vehiculeRepository.findByTarifJournalierGreaterThanEqual(tarif);
    }

    @Override
    public List<Vehicule> rechercherParMarqueEtDisponibles(String marque) {
        return vehiculeRepository.findByMarqueIgnoreCaseAndStatut(marque, StatutVehicule.DISPONIBLE);
    }

    @Override
    public List<Vehicule> rechercherParDeuxCategories(CategorieVehicule categorie1, CategorieVehicule categorie2) {
        return vehiculeRepository.findByCategorieOrCategorie(categorie1, categorie2);
    }

    @Override
    public List<Vehicule> rechercherParMarqueEtTarifInferieurA(String marque, BigDecimal tarif) {
        return vehiculeRepository.findByMarqueIgnoreCaseAndTarifJournalierLessThan(marque, tarif);
    }

    @Override
    public List<Vehicule> getVehiculesDisponiblesTriesCroissant() {
        return vehiculeRepository.findByStatutOrderByTarifJournalierAsc(StatutVehicule.DISPONIBLE);
    }

    @Override
    public List<Vehicule> getVehiculesTriesDecroissant() {
        return vehiculeRepository.findAllByOrderByTarifJournalierDesc();
    }

    // --- Atelier JPQL (Week 10) ---

    @Override
    public List<Vehicule> getVehiculesByAgenceJPQL(Long idAgence) {
        return vehiculeRepository.getVehiculesByAgence(idAgence);
    }
}
