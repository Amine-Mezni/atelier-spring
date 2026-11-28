package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.service.IMaintenanceService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.MaintenanceDTO;
import tn.esprit.autoloc.web.mapper.MaintenanceMapper;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/maintenances")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Maintenances", description = "Suivi des opérations d'entretien et réparations des véhicules")
public class MaintenanceController {

    private final IMaintenanceService maintenanceService;
    private final IVehiculeService vehiculeService;
    private final MaintenanceMapper maintenanceMapper;

    @PostMapping
    @Operation(summary = "Planifier une opération de maintenance")
    public ResponseEntity<MaintenanceDTO> planifierMaintenance(@Valid @RequestBody MaintenanceDTO dto) {
        Maintenance entity = maintenanceMapper.toEntity(dto);
        if (dto.getIdVehicule() != null) {
            entity.setVehicule(vehiculeService.getVehiculeById(dto.getIdVehicule()));
        }
        Maintenance nouvelle = maintenanceService.planifierMaintenance(entity);
        return new ResponseEntity<>(maintenanceMapper.toDto(nouvelle), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Lister l'historique de toutes les maintenances")
    public ResponseEntity<List<MaintenanceDTO>> getAllMaintenances() {
        return ResponseEntity.ok(maintenanceMapper.toDtoList(maintenanceService.getAllMaintenances()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter le détail d'une maintenance")
    public ResponseEntity<MaintenanceDTO> getMaintenanceById(@PathVariable Long id) {
        return ResponseEntity.ok(maintenanceMapper.toDto(maintenanceService.getMaintenanceById(id)));
    }

    @GetMapping("/vehicule/{idVehicule}")
    @Operation(summary = "Consulter le carnet d'entretien d'un véhicule")
    public ResponseEntity<List<MaintenanceDTO>> getMaintenancesParVehicule(@PathVariable Long idVehicule) {
        return ResponseEntity.ok(maintenanceMapper.toDtoList(maintenanceService.getMaintenancesParVehicule(idVehicule)));
    }

    // --- Week 9 : Atelier Keyword ---

    @GetMapping("/recherche/date-fin-entre")
    @Operation(summary = "[Keyword #16] Maintenances dont la date de fin est comprise entre deux dates")
    public ResponseEntity<List<MaintenanceDTO>> rechercherDateFinEntre(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return ResponseEntity.ok(maintenanceMapper.toDtoList(
                maintenanceService.rechercherMaintenancesDateFinEntre(dateDebut, dateFin)));
    }

    @GetMapping("/en-cours")
    @Operation(summary = "[Keyword Bonus] Maintenances en cours (dateFin est null)")
    public ResponseEntity<List<MaintenanceDTO>> getMaintenancesEnCours() {
        return ResponseEntity.ok(maintenanceMapper.toDtoList(maintenanceService.getMaintenancesEnCours()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour les données d'une maintenance")
    public ResponseEntity<MaintenanceDTO> modifierMaintenance(@PathVariable Long id, @Valid @RequestBody MaintenanceDTO dto) {
        Maintenance entity = maintenanceMapper.toEntity(dto);
        if (dto.getIdVehicule() != null) {
            entity.setVehicule(vehiculeService.getVehiculeById(dto.getIdVehicule()));
        }
        return ResponseEntity.ok(maintenanceMapper.toDto(maintenanceService.modifierMaintenance(id, entity)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un enregistrement de maintenance")
    public ResponseEntity<Void> supprimerMaintenance(@PathVariable Long id) {
        maintenanceService.supprimerMaintenance(id);
        return ResponseEntity.noContent().build();
    }
}
