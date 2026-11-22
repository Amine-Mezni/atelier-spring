package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IPaiementService;
import tn.esprit.autoloc.web.dto.PaiementDTO;
import tn.esprit.autoloc.web.mapper.PaiementMapper;

import java.util.List;

@RestController
@RequestMapping("/api/paiements")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Paiements", description = "Gestion des règlements et paiements des contrats")
public class PaiementController {

    private final IPaiementService paiementService;
    private final IContratService contratService;
    private final PaiementMapper paiementMapper;

    @PostMapping
    @Operation(summary = "Enregistrer un nouveau paiement")
    public ResponseEntity<PaiementDTO> enregistrerPaiement(@Valid @RequestBody PaiementDTO dto) {
        Paiement entity = paiementMapper.toEntity(dto);
        if (dto.getIdContrat() != null) {
            entity.setContrat(contratService.getContratById(dto.getIdContrat()));
        }
        Paiement nouveau = paiementService.enregistrerPaiement(entity);
        return new ResponseEntity<>(paiementMapper.toDto(nouveau), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Lister l'ensemble des paiements")
    public ResponseEntity<List<PaiementDTO>> getAllPaiements() {
        return ResponseEntity.ok(paiementMapper.toDtoList(paiementService.getAllPaiements()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un paiement par son identifiant")
    public ResponseEntity<PaiementDTO> getPaiementById(@PathVariable Long id) {
        return ResponseEntity.ok(paiementMapper.toDto(paiementService.getPaiementById(id)));
    }

    @GetMapping("/contrat/{idContrat}")
    @Operation(summary = "Consulter les paiements rattachés à un contrat")
    public ResponseEntity<List<PaiementDTO>> getPaiementsParContrat(@PathVariable Long idContrat) {
        return ResponseEntity.ok(paiementMapper.toDtoList(paiementService.getPaiementsParContrat(idContrat)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un paiement")
    public ResponseEntity<Void> supprimerPaiement(@PathVariable Long id) {
        paiementService.supprimerPaiement(id);
        return ResponseEntity.noContent().build();
    }
}
