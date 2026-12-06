package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.web.dto.ClientDTO;
import tn.esprit.autoloc.web.mapper.ClientMapper;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Clients", description = "Gestion des clients de l'application AutoLoc")
public class ClientController {

    private final IClientService clientService;
    private final ClientMapper clientMapper;

    @PostMapping
    @Operation(summary = "Inscrire un nouveau client")
    public ResponseEntity<ClientDTO> ajouterClient(@Valid @RequestBody ClientDTO dto) {
        Client nouveau = clientService.ajouterClient(clientMapper.toEntity(dto));
        return new ResponseEntity<>(clientMapper.toDto(nouveau), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Récupérer la liste complète des clients")
    public ResponseEntity<List<ClientDTO>> getAllClients() {
        return ResponseEntity.ok(clientMapper.toDtoList(clientService.getAllClients()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter le profil d'un client par son identifiant")
    public ResponseEntity<ClientDTO> getClientById(@PathVariable Long id) {
        return ResponseEntity.ok(clientMapper.toDto(clientService.getClientById(id)));
    }

    @GetMapping("/jpql/count-reservations")
    @Operation(summary = "[Week 10 - JPQL #4] Compter le nombre de réservations effectuées par chaque client")
    public ResponseEntity<List<Object[]>> countReservationsByClient() {
        return ResponseEntity.ok(clientService.countReservationsByClient());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier les coordonnées d'un client")
    public ResponseEntity<ClientDTO> modifierClient(@PathVariable Long id, @Valid @RequestBody ClientDTO dto) {
        Client modifie = clientService.modifierClient(id, clientMapper.toEntity(dto));
        return ResponseEntity.ok(clientMapper.toDto(modifie));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer le compte d'un client")
    public ResponseEntity<Void> supprimerClient(@PathVariable Long id) {
        clientService.supprimerClient(id);
        return ResponseEntity.noContent().build();
    }
}
