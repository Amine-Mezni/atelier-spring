package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.AgenceRepository;
import tn.esprit.autoloc.web.exception.ResourceNotFoundException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AgenceServiceImpl implements IAgenceService {

    private static final String AGENCE_NOT_FOUND = "Agence non trouvée avec l'identifiant : ";

    private final AgenceRepository agenceRepository;

    @Override
    public Agence ajouterAgence(Agence agence) {
        return agenceRepository.save(agence);
    }

    @Override
    public List<Agence> getAllAgences() {
        return agenceRepository.findAll();
    }

    @Override
    public Agence getAgenceById(Long idAgence) {
        return agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException(AGENCE_NOT_FOUND + idAgence));
    }

    @Override
    public Agence modifierAgence(Long idAgence, Agence agence) {
        Agence existante = getAgenceById(idAgence);
        existante.setNom(agence.getNom());
        existante.setVille(agence.getVille());
        existante.setAdresse(agence.getAdresse());
        existante.setTelephone(agence.getTelephone());
        return agenceRepository.save(existante);
    }

    @Override
    public void supprimerAgence(Long idAgence) {
        if (!agenceRepository.existsById(idAgence)) {
            throw new ResourceNotFoundException("Impossible de supprimer : " + AGENCE_NOT_FOUND + idAgence);
        }
        agenceRepository.deleteById(idAgence);
    }

    @Override
    public List<Agence> getAgencesParVille(String ville) {
        return agenceRepository.findByVilleIgnoreCase(ville);
    }

    @Override
    public List<Agence> rechercherAgencesParNomFinissantPar(String suffix) {
        return agenceRepository.findByNomEndingWithIgnoreCase(suffix);
    }

    @Override
    public List<Object[]> countVehiculesByAgence() {
        return agenceRepository.countVehiculesByAgence();
    }
}
