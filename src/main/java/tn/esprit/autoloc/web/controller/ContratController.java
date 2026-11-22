package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.mapper.ContratMapper;

import java.util.List;

@RestController
@RequestMapping("/api/contrats")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Contrats", description = "Gestion des contrats de location")
public class ContratController {

    private final IContratService contratService;
    private final IReservationService reservationService;
    private final ContratMapper contratMapper;

    @PostMapping
    @Operation(summary = "Établir un nouveau contrat de location")
    public ResponseEntity<ContratDTO> creerContrat(@Valid @RequestBody ContratDTO dto) {
        Contrat entity = contratMapper.toEntity(dto);
        if (dto.getIdReservation() != null) {
            entity.setReservation(reservationService.getReservationById(dto.getIdReservation()));
        }
        Contrat nouveau = contratService.creerContrat(entity);
        return new ResponseEntity<>(contratMapper.toDto(nouveau), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Consulter l'ensemble des contrats")
    public ResponseEntity<List<ContratDTO>> getAllContrats() {
        return ResponseEntity.ok(contratMapper.toDtoList(contratService.getAllContrats()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un contrat spécifique par son identifiant")
    public ResponseEntity<ContratDTO> getContratById(@PathVariable Long id) {
        return ResponseEntity.ok(contratMapper.toDto(contratService.getContratById(id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour les termes d'un contrat")
    public ResponseEntity<ContratDTO> modifierContrat(@PathVariable Long id, @Valid @RequestBody ContratDTO dto) {
        Contrat entity = contratMapper.toEntity(dto);
        if (dto.getIdReservation() != null) {
            entity.setReservation(reservationService.getReservationById(dto.getIdReservation()));
        }
        return ResponseEntity.ok(contratMapper.toDto(contratService.modifierContrat(id, entity)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un contrat et ses paiements associés en cascade")
    public ResponseEntity<Void> supprimerContrat(@PathVariable Long id) {
        contratService.supprimerContrat(id);
        return ResponseEntity.noContent().build();
    }
}
