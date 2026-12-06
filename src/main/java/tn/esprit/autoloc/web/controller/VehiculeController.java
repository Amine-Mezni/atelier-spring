package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/vehicules")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Véhicules", description = "Gestion du parc de véhicules, affectations, recherches Keywords et JPQL")
public class VehiculeController {

    private final IVehiculeService vehiculeService;
    private final IAgenceService agenceService;
    private final VehiculeMapper vehiculeMapper;

    @PostMapping
    @Operation(summary = "Ajouter un véhicule au parc (avec validation DTO)")
    public ResponseEntity<VehiculeDTO> ajouterVehicule(@Valid @RequestBody VehiculeDTO dto) {
        Vehicule entity = vehiculeMapper.toEntity(dto);
        if (dto.getIdAgence() != null) {
            entity.setAgence(agenceService.getAgenceById(dto.getIdAgence()));
        }
        Vehicule nouveau = vehiculeService.ajouterVehicule(entity);
        return new ResponseEntity<>(vehiculeMapper.toDto(nouveau), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Consulter l'ensemble de la flotte de véhicules")
    public ResponseEntity<List<VehiculeDTO>> getAllVehicules() {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.getAllVehicules()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter les détails d'un véhicule")
    public ResponseEntity<VehiculeDTO> getVehiculeById(@PathVariable Long id) {
        return ResponseEntity.ok(vehiculeMapper.toDto(vehiculeService.getVehiculeById(id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier les informations d'un véhicule")
    public ResponseEntity<VehiculeDTO> modifierVehicule(@PathVariable Long id, @Valid @RequestBody VehiculeDTO dto) {
        Vehicule entity = vehiculeMapper.toEntity(dto);
        if (dto.getIdAgence() != null) {
            entity.setAgence(agenceService.getAgenceById(dto.getIdAgence()));
        }
        return ResponseEntity.ok(vehiculeMapper.toDto(vehiculeService.modifierVehicule(id, entity)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Retirer un véhicule du parc")
    public ResponseEntity<Void> supprimerVehicule(@PathVariable Long id) {
        vehiculeService.supprimerVehicule(id);
        return ResponseEntity.noContent().build();
    }

    // --- Week 8 : Affectations / Désaffectations (@ManyToOne & @ManyToMany) ---

    @PutMapping("/{idVehicule}/affecter-agence/{idAgence}")
    @Operation(summary = "[Week 8 - @ManyToOne] Affecter un véhicule à une agence")
    public ResponseEntity<VehiculeDTO> affecterVehicule(@PathVariable Long idVehicule, @PathVariable Long idAgence) {
        return ResponseEntity.ok(vehiculeMapper.toDto(vehiculeService.affecterVehicule(idVehicule, idAgence)));
    }

    @PutMapping("/{idVehicule}/desaffecter-agence")
    @Operation(summary = "[Week 8 - @ManyToOne] Désaffecter un véhicule de son agence")
    public ResponseEntity<VehiculeDTO> desaffecterVehicule(@PathVariable Long idVehicule) {
        return ResponseEntity.ok(vehiculeMapper.toDto(vehiculeService.desaffecterVehicule(idVehicule)));
    }

    @PutMapping("/{idVehicule}/affecter-equipement/{idEquipement}")
    @Operation(summary = "[Week 8 - @ManyToMany] Installer un équipement sur un véhicule")
    public ResponseEntity<VehiculeDTO> affecterEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        return ResponseEntity.ok(vehiculeMapper.toDto(vehiculeService.affecterEquipement(idVehicule, idEquipement)));
    }

    @DeleteMapping("/{idVehicule}/desaffecter-equipement/{idEquipement}")
    @Operation(summary = "[Week 8 - @ManyToMany] Retirer un équipement d'un véhicule")
    public ResponseEntity<VehiculeDTO> desaffecterEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        return ResponseEntity.ok(vehiculeMapper.toDto(vehiculeService.desaffecterEquipement(idVehicule, idEquipement)));
    }

    // --- Week 9 : Atelier Keyword (Spring Data JPA Derived Queries) ---

    @GetMapping("/marque/{marque}")
    @Operation(summary = "[Keyword #1] Rechercher tous les véhicules ayant une marque précise")
    public ResponseEntity<List<VehiculeDTO>> getVehiculesParMarque(@PathVariable String marque) {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.getVehiculesParMarque(marque)));
    }

    @GetMapping("/categorie/{categorie}")
    @Operation(summary = "[Keyword #2] Filtrer les véhicules par catégorie")
    public ResponseEntity<List<VehiculeDTO>> getVehiculesParCategorie(@PathVariable CategorieVehicule categorie) {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.getVehiculesParCategorie(categorie)));
    }

    @GetMapping("/disponibles")
    @Operation(summary = "[Keyword #3] Lister uniquement les véhicules disponibles à la location")
    public ResponseEntity<List<VehiculeDTO>> getVehiculesDisponibles() {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.getVehiculesDisponibles()));
    }

    @GetMapping("/agence/{idAgence}")
    @Operation(summary = "Lister les véhicules affectés à une agence")
    public ResponseEntity<List<VehiculeDTO>> getVehiculesParAgence(@PathVariable Long idAgence) {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.getVehiculesParAgence(idAgence)));
    }

    @GetMapping("/recherche/marque-contient")
    @Operation(summary = "[Keyword #5] Rechercher les véhicules dont la marque contient une chaîne")
    public ResponseEntity<List<VehiculeDTO>> rechercherParMarqueContenant(@RequestParam String marque) {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.rechercherParMarqueContenant(marque)));
    }

    @GetMapping("/recherche/modele-commence")
    @Operation(summary = "[Keyword #6] Rechercher les véhicules dont le modèle commence par une chaîne")
    public ResponseEntity<List<VehiculeDTO>> rechercherParModeleCommencantPar(@RequestParam String prefix) {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.rechercherParModeleCommencantPar(prefix)));
    }

    @GetMapping("/recherche/tarif-superieur")
    @Operation(summary = "[Keyword #8] Véhicules dont le tarif est supérieur à un montant (défaut 100 DT)")
    public ResponseEntity<List<VehiculeDTO>> rechercherTarifSuperieurA(
            @RequestParam(defaultValue = "100") BigDecimal tarif) {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.rechercherTarifSuperieurA(tarif)));
    }

    @GetMapping("/recherche/tarif-inferieur")
    @Operation(summary = "[Keyword #9] Véhicules dont le tarif est inférieur à un montant (défaut 50 DT)")
    public ResponseEntity<List<VehiculeDTO>> rechercherTarifInferieurA(
            @RequestParam(defaultValue = "50") BigDecimal tarif) {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.rechercherTarifInferieurA(tarif)));
    }

    @GetMapping("/recherche/tarif-superieur-egal")
    @Operation(summary = "[Keyword #10] Véhicules dont le tarif est supérieur ou égal à un montant (défaut 80 DT)")
    public ResponseEntity<List<VehiculeDTO>> rechercherTarifSuperieurOuEgalA(
            @RequestParam(defaultValue = "80") BigDecimal tarif) {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.rechercherTarifSuperieurOuEgalA(tarif)));
    }

    @GetMapping("/recherche/marque-disponibles")
    @Operation(summary = "[Keyword #11] Véhicules d'une marque donnée ET ayant le statut DISPONIBLE")
    public ResponseEntity<List<VehiculeDTO>> rechercherParMarqueEtDisponibles(@RequestParam String marque) {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.rechercherParMarqueEtDisponibles(marque)));
    }

    @GetMapping("/recherche/categories")
    @Operation(summary = "[Keyword #12] Véhicules appartenant à la catégorie 1 OU catégorie 2 (défaut SUV ou BERLINE)")
    public ResponseEntity<List<VehiculeDTO>> rechercherParDeuxCategories(
            @RequestParam(defaultValue = "SUV") CategorieVehicule categorie1,
            @RequestParam(defaultValue = "BERLINE") CategorieVehicule categorie2) {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.rechercherParDeuxCategories(categorie1, categorie2)));
    }

    @GetMapping("/recherche/marque-tarif-inferieur")
    @Operation(summary = "[Keyword #13] Véhicules d'une marque donnée ET dont le tarif est inférieur à un montant (défaut 100 DT)")
    public ResponseEntity<List<VehiculeDTO>> rechercherParMarqueEtTarifInferieurA(
            @RequestParam String marque,
            @RequestParam(defaultValue = "100") BigDecimal tarif) {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.rechercherParMarqueEtTarifInferieurA(marque, tarif)));
    }

    @GetMapping("/disponibles/tries-croissant")
    @Operation(summary = "[Keyword #17] Afficher les véhicules disponibles classés par tarif croissant")
    public ResponseEntity<List<VehiculeDTO>> getVehiculesDisponiblesTriesCroissant() {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.getVehiculesDisponiblesTriesCroissant()));
    }

    @GetMapping("/tries-decroissant")
    @Operation(summary = "[Keyword #18] Afficher tous les véhicules classés par tarif décroissant")
    public ResponseEntity<List<VehiculeDTO>> getVehiculesTriesDecroissant() {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.getVehiculesTriesDecroissant()));
    }

    // --- Week 10 : Atelier JPQL ---

    @GetMapping("/jpql/agence/{idAgence}")
    @Operation(summary = "[Week 10 - JPQL #1] Afficher les véhicules appartenant à une agence donnée")
    public ResponseEntity<List<VehiculeDTO>> getVehiculesByAgenceJPQL(@PathVariable Long idAgence) {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.getVehiculesByAgenceJPQL(idAgence)));
    }
}
