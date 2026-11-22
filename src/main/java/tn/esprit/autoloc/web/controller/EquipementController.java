package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.service.IEquipementService;
import tn.esprit.autoloc.web.dto.EquipementDTO;
import tn.esprit.autoloc.web.mapper.EquipementMapper;

import java.util.List;

@RestController
@RequestMapping("/api/equipements")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Équipements", description = "Gestion du catalogue des équipements optionnels")
public class EquipementController {

    private final IEquipementService equipementService;
    private final EquipementMapper equipementMapper;

    @PostMapping
    @Operation(summary = "Ajouter un équipement au catalogue")
    public ResponseEntity<EquipementDTO> ajouterEquipement(@Valid @RequestBody EquipementDTO dto) {
        Equipement nouveau = equipementService.ajouterEquipement(equipementMapper.toEntity(dto));
        return new ResponseEntity<>(equipementMapper.toDto(nouveau), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Lister tous les équipements disponibles")
    public ResponseEntity<List<EquipementDTO>> getAllEquipements() {
        return ResponseEntity.ok(equipementMapper.toDtoList(equipementService.getAllEquipements()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un équipement par son identifiant")
    public ResponseEntity<EquipementDTO> getEquipementById(@PathVariable Long id) {
        return ResponseEntity.ok(equipementMapper.toDto(equipementService.getEquipementById(id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier le libellé d'un équipement")
    public ResponseEntity<EquipementDTO> modifierEquipement(@PathVariable Long id, @Valid @RequestBody EquipementDTO dto) {
        Equipement modifie = equipementService.modifierEquipement(id, equipementMapper.toEntity(dto));
        return ResponseEntity.ok(equipementMapper.toDto(modifie));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un équipement du catalogue")
    public ResponseEntity<Void> supprimerEquipement(@PathVariable Long id) {
        equipementService.supprimerEquipement(id);
        return ResponseEntity.noContent().build();
    }
}
