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
    @GetMapping("/disponibles")
    @Operation(summary = "Lister uniquement les vehicules disponibles a la location")
    public ResponseEntity<List<VehiculeDTO>> getVehiculesDisponibles() {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.getVehiculesDisponibles()));
    }

    @GetMapping("/categorie/{categorie}")
    @Operation(summary = "Filtrer les vehicules par categorie")
    public ResponseEntity<List<VehiculeDTO>> getVehiculesParCategorie(@PathVariable CategorieVehicule categorie) {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.getVehiculesParCategorie(categorie)));
    }

    @GetMapping("/agence/{idAgence}")
    @Operation(summary = "Lister les vehicules affectes a une agence")
    public ResponseEntity<List<VehiculeDTO>> getVehiculesParAgence(@PathVariable Long idAgence) {
        return ResponseEntity.ok(vehiculeMapper.toDtoList(vehiculeService.getVehiculesParAgence(idAgence)));
    }
}
