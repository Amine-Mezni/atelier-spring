package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Agence;

import java.util.List;

@Repository
public interface AgenceRepository extends JpaRepository<Agence, Long> {

    // --- Atelier Keyword (Week 9) ---
    List<Agence> findByVille(String ville);
    List<Agence> findByVilleIgnoreCase(String ville);
    List<Agence> findByNomContainingIgnoreCase(String nom);
    List<Agence> findByNomEndingWithIgnoreCase(String suffix);

    // --- Atelier JPQL (Week 10) ---
    @Query("SELECT a.nom, COUNT(v) FROM Agence a LEFT JOIN a.vehicules v GROUP BY a.idAgence, a.nom")
    List<Object[]> countVehiculesByAgence();
}
