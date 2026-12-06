package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.mapper.AgenceMapper;

import java.util.List;

@RestController
@RequestMapping("/api/agences")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Agences", description = "Gestion des agences du réseau AutoLoc")
public class AgenceController {

    private final IAgenceService agenceService;
    private final AgenceMapper agenceMapper;

    @PostMapping
    @Operation(summary = "Ajouter une nouvelle agence")
    public ResponseEntity<AgenceDTO> ajouterAgence(@Valid @RequestBody AgenceDTO dto) {
        Agence nouvelle = agenceService.ajouterAgence(agenceMapper.toEntity(dto));
        return new ResponseEntity<>(agenceMapper.toDto(nouvelle), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Consulter toutes les agences")
    public ResponseEntity<List<AgenceDTO>> getAllAgences() {
        return ResponseEntity.ok(agenceMapper.toDtoList(agenceService.getAllAgences()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une agence par son identifiant")
    public ResponseEntity<AgenceDTO> getAgenceById(@PathVariable Long id) {
        return ResponseEntity.ok(agenceMapper.toDto(agenceService.getAgenceById(id)));
    }

    @GetMapping("/ville/{ville}")
    @Operation(summary = "[Keyword #4] Filtrer les agences situées dans une ville donnée")
    public ResponseEntity<List<AgenceDTO>> getAgencesParVille(@PathVariable String ville) {
        return ResponseEntity.ok(agenceMapper.toDtoList(agenceService.getAgencesParVille(ville)));
    }

    @GetMapping("/recherche/nom-finit-par")
    @Operation(summary = "[Keyword #7] Rechercher les agences dont le nom se termine par une chaîne")
    public ResponseEntity<List<AgenceDTO>> rechercherParNomFinissantPar(@RequestParam String suffix) {
        return ResponseEntity.ok(agenceMapper.toDtoList(agenceService.rechercherAgencesParNomFinissantPar(suffix)));
    }

    @GetMapping("/jpql/count-vehicules")
    @Operation(summary = "[Week 10 - JPQL #3] Compter le nombre de véhicules de chaque agence")
    public ResponseEntity<List<Object[]>> countVehiculesByAgence() {
        return ResponseEntity.ok(agenceService.countVehiculesByAgence());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour une agence existante")
    public ResponseEntity<AgenceDTO> modifierAgence(@PathVariable Long id, @Valid @RequestBody AgenceDTO dto) {
        Agence modifiee = agenceService.modifierAgence(id, agenceMapper.toEntity(dto));
        return ResponseEntity.ok(agenceMapper.toDto(modifiee));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une agence")
    public ResponseEntity<Void> supprimerAgence(@PathVariable Long id) {
        agenceService.supprimerAgence(id);
        return ResponseEntity.noContent().build();
    }
}
