package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.repository.MaintenanceRepository;
import tn.esprit.autoloc.web.exception.ResourceNotFoundException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MaintenanceServiceImpl implements IMaintenanceService {

    private static final String MAINTENANCE_NOT_FOUND = "Maintenance non trouvée avec l'identifiant : ";

    private final MaintenanceRepository maintenanceRepository;

    @Override
    public Maintenance planifierMaintenance(Maintenance maintenance) {
        return maintenanceRepository.save(maintenance);
    }

    @Override
    public List<Maintenance> getAllMaintenances() {
        return maintenanceRepository.findAll();
    }

    @Override
    public Maintenance getMaintenanceById(Long idMaintenance) {
        return maintenanceRepository.findById(idMaintenance)
                .orElseThrow(() -> new ResourceNotFoundException(MAINTENANCE_NOT_FOUND + idMaintenance));
    }

    @Override
    public Maintenance modifierMaintenance(Long idMaintenance, Maintenance maintenance) {
        Maintenance existante = getMaintenanceById(idMaintenance);
        existante.setDateDebut(maintenance.getDateDebut());
        existante.setDateFin(maintenance.getDateFin());
        existante.setDescription(maintenance.getDescription());
        if (maintenance.getVehicule() != null) {
            existante.setVehicule(maintenance.getVehicule());
        }
        return maintenanceRepository.save(existante);
    }

    @Override
    public void supprimerMaintenance(Long idMaintenance) {
        if (!maintenanceRepository.existsById(idMaintenance)) {
            throw new ResourceNotFoundException("Impossible de supprimer : " + MAINTENANCE_NOT_FOUND + idMaintenance);
        }
        maintenanceRepository.deleteById(idMaintenance);
    }

    @Override
    public List<Maintenance> getMaintenancesParVehicule(Long idVehicule) {
        return maintenanceRepository.findByVehiculeIdVehicule(idVehicule);
    }

    @Override
    public List<Maintenance> rechercherMaintenancesDateFinEntre(LocalDate dateDebut, LocalDate dateFin) {
        return maintenanceRepository.findByDateFinBetween(dateDebut, dateFin);
    }

    @Override
    public List<Maintenance> getMaintenancesEnCours() {
        return maintenanceRepository.findByDateFinIsNull();
    }
}
