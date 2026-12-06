package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.ReservationDTO;
import tn.esprit.autoloc.web.mapper.ReservationMapper;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Réservations", description = "Gestion des réservations de véhicules")
public class ReservationController {

    private final IReservationService reservationService;
    private final IClientService clientService;
    private final IVehiculeService vehiculeService;
    private final ReservationMapper reservationMapper;

    @PostMapping
    @Operation(summary = "Créer une réservation")
    public ResponseEntity<ReservationDTO> creerReservation(@Valid @RequestBody ReservationDTO dto) {
        Reservation entity = reservationMapper.toEntity(dto);
        if (dto.getIdClient() != null) {
            entity.setClient(clientService.getClientById(dto.getIdClient()));
        }
        if (dto.getIdVehicule() != null) {
            entity.setVehicule(vehiculeService.getVehiculeById(dto.getIdVehicule()));
        }
        Reservation nouvelle = reservationService.creerReservation(entity);
        return new ResponseEntity<>(reservationMapper.toDto(nouvelle), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Consulter toutes les réservations")
    public ResponseEntity<List<ReservationDTO>> getAllReservations() {
        return ResponseEntity.ok(reservationMapper.toDtoList(reservationService.getAllReservations()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une réservation par son identifiant")
    public ResponseEntity<ReservationDTO> getReservationById(@PathVariable Long id) {
        return ResponseEntity.ok(reservationMapper.toDto(reservationService.getReservationById(id)));
    }

    @GetMapping("/client/{idClient}")
    @Operation(summary = "Consulter les réservations d'un client")
    public ResponseEntity<List<ReservationDTO>> getReservationsParClient(@PathVariable Long idClient) {
        return ResponseEntity.ok(reservationMapper.toDtoList(reservationService.getReservationsParClient(idClient)));
    }

    // --- Week 9 : Atelier Keyword ---

    @GetMapping("/recherche/debut-apres")
    @Operation(summary = "[Keyword #14] Réservations dont la date de début est postérieure à une date (ex: 2026-01-01)")
    public ResponseEntity<List<ReservationDTO>> rechercherDebutApres(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(reservationMapper.toDtoList(reservationService.rechercherReservationsDebutApres(date)));
    }

    @GetMapping("/recherche/fin-avant")
    @Operation(summary = "[Keyword #15] Réservations dont la date de fin est antérieure à une date (ex: 2027-12-31)")
    public ResponseEntity<List<ReservationDTO>> rechercherFinAvant(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(reservationMapper.toDtoList(reservationService.rechercherReservationsFinAvant(date)));
    }

    // --- Week 10 : Atelier JPQL ---

    @GetMapping("/jpql/client/{idClient}")
    @Operation(summary = "[Week 10 - JPQL #2] Afficher les réservations effectuées par un client")
    public ResponseEntity<List<ReservationDTO>> getReservationsByClientJPQL(@PathVariable Long idClient) {
        return ResponseEntity.ok(reservationMapper.toDtoList(reservationService.getReservationsByClientJPQL(idClient)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une réservation existante")
    public ResponseEntity<ReservationDTO> modifierReservation(@PathVariable Long id, @Valid @RequestBody ReservationDTO dto) {
        Reservation entity = reservationMapper.toEntity(dto);
        if (dto.getIdClient() != null) {
            entity.setClient(clientService.getClientById(dto.getIdClient()));
        }
        if (dto.getIdVehicule() != null) {
            entity.setVehicule(vehiculeService.getVehiculeById(dto.getIdVehicule()));
        }
        return ResponseEntity.ok(reservationMapper.toDto(reservationService.modifierReservation(id, entity)));
    }

    @PatchMapping("/{id}/annuler")
    @Operation(summary = "Annuler une réservation")
    public ResponseEntity<Void> annulerReservation(@PathVariable Long id) {
        reservationService.annulerReservation(id);
        return ResponseEntity.noContent().build();
    }
}
