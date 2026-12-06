package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByImmatriculation(String immatriculation);

    // --- Atelier Keyword (Week 9) : Recherches simples ---
    List<Vehicule> findByMarqueIgnoreCase(String marque);
    List<Vehicule> findByCategorie(CategorieVehicule categorie);
    List<Vehicule> findByStatut(StatutVehicule statut);

    // --- Atelier Keyword (Week 9) : Recherches partielles ---
    List<Vehicule> findByMarqueContainingIgnoreCase(String marque);
    List<Vehicule> findByModeleStartingWithIgnoreCase(String prefix);

    // --- Atelier Keyword (Week 9) : Comparaisons numériques ---
    List<Vehicule> findByTarifJournalierGreaterThan(BigDecimal tarif);
    List<Vehicule> findByTarifJournalierLessThan(BigDecimal tarif);
    List<Vehicule> findByTarifJournalierGreaterThanEqual(BigDecimal tarif);

    // --- Atelier Keyword (Week 9) : Combinaisons ---
    List<Vehicule> findByMarqueIgnoreCaseAndStatut(String marque, StatutVehicule statut);
    List<Vehicule> findByCategorieOrCategorie(CategorieVehicule categorie1, CategorieVehicule categorie2);
    List<Vehicule> findByMarqueIgnoreCaseAndTarifJournalierLessThan(String marque, BigDecimal tarif);

    // --- Atelier Keyword (Week 9) : Tri des résultats ---
    List<Vehicule> findByStatutOrderByTarifJournalierAsc(StatutVehicule statut);
    List<Vehicule> findAllByOrderByTarifJournalierDesc();

    List<Vehicule> findByAgenceIdAgence(Long idAgence);
    List<Vehicule> findByAgenceVilleAndStatut(String ville, StatutVehicule statut);

    // --- Atelier JPQL (Week 10) ---
    @Query("SELECT v FROM Vehicule v WHERE v.agence.idAgence = :idAgence")
    List<Vehicule> getVehiculesByAgence(@Param("idAgence") Long idAgence);
}
