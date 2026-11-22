package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IEmployeService;
import tn.esprit.autoloc.web.dto.EmployeDTO;
import tn.esprit.autoloc.web.mapper.EmployeMapper;

import java.util.List;

@RestController
@RequestMapping("/api/employes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Employés", description = "Gestion du personnel des agences AutoLoc et affectations")
public class EmployeController {

    private final IEmployeService employeService;
    private final IAgenceService agenceService;
    private final EmployeMapper employeMapper;

    @PostMapping
    @Operation(summary = "Enregistrer un nouvel employé")
    public ResponseEntity<EmployeDTO> ajouterEmploye(@Valid @RequestBody EmployeDTO dto) {
        Employe entity = employeMapper.toEntity(dto);
        if (dto.getIdAgence() != null) {
            entity.setAgence(agenceService.getAgenceById(dto.getIdAgence()));
        }
        Employe nouveau = employeService.ajouterEmploye(entity);
        return new ResponseEntity<>(employeMapper.toDto(nouveau), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Liste de tous les employés")
    public ResponseEntity<List<EmployeDTO>> getAllEmployes() {
        return ResponseEntity.ok(employeMapper.toDtoList(employeService.getAllEmployes()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un employé par son identifiant")
    public ResponseEntity<EmployeDTO> getEmployeById(@PathVariable Long id) {
        return ResponseEntity.ok(employeMapper.toDto(employeService.getEmployeById(id)));
    }

    @GetMapping("/agence/{idAgence}")
    @Operation(summary = "Obtenir les employés d'une agence")
    public ResponseEntity<List<EmployeDTO>> getEmployesParAgence(@PathVariable Long idAgence) {
        return ResponseEntity.ok(employeMapper.toDtoList(employeService.getEmployesParAgence(idAgence)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier les informations d'un employé")
    public ResponseEntity<EmployeDTO> modifierEmploye(@PathVariable Long id, @Valid @RequestBody EmployeDTO dto) {
        Employe entity = employeMapper.toEntity(dto);
        if (dto.getIdAgence() != null) {
            entity.setAgence(agenceService.getAgenceById(dto.getIdAgence()));
        }
        return ResponseEntity.ok(employeMapper.toDto(employeService.modifierEmploye(id, entity)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un employé")
    public ResponseEntity<Void> supprimerEmploye(@PathVariable Long id) {
        employeService.supprimerEmploye(id);
        return ResponseEntity.noContent().build();
    }

    // --- Week 8 : Affectation / Désaffectation (@ManyToOne) ---

    @PutMapping("/{idEmploye}/desaffecter")
    @Operation(summary = "[Week 8 - @ManyToOne] Désaffecter un employé de son agence actuelle")
    public ResponseEntity<EmployeDTO> desaffecterEmploye(@PathVariable Long idEmploye) {
        return ResponseEntity.ok(employeMapper.toDto(employeService.desaffecterEmploye(idEmploye)));
    }

    @PutMapping("/{idEmploye}/affecter/{idAgence}")
    @Operation(summary = "[Week 8 - @ManyToOne] Affecter un employé à une agence")
    public ResponseEntity<EmployeDTO> affecterEmploye(@PathVariable Long idEmploye, @PathVariable Long idAgence) {
        return ResponseEntity.ok(employeMapper.toDto(employeService.affecterEmploye(idEmploye, idAgence)));
    }
}
