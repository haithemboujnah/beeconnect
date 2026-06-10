package beeconnect.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import beeconnect.entities.Agriculteur;
import beeconnect.repositories.AgriculteurRepository;

@Service
public class AgriculteurServiceImp implements AgriculteurService{
	
	@Autowired 
	private AgriculteurRepository agriculteurRepository;


    public AgriculteurServiceImp(AgriculteurRepository agriculteurRepository) {
		super();
		this.agriculteurRepository = agriculteurRepository;
	}


	@Override
    public Agriculteur createAgriculteur(Agriculteur agriculteur) {
        
        return agriculteurRepository.save(agriculteur);
    }
	
	
	@Override
    public void updateAgriculteurById(Long agriId, Agriculteur updatedAgriculteur) {
        Optional<Agriculteur> existingAgriculteurOptional = agriculteurRepository.findById(agriId);

        if (existingAgriculteurOptional.isPresent()) {
            Agriculteur existingAgriculteur = existingAgriculteurOptional.get();

            
            existingAgriculteur.setNom(updatedAgriculteur.getNom());
            existingAgriculteur.setAdresse(updatedAgriculteur.getAdresse());
            existingAgriculteur.setLignedecontact(updatedAgriculteur.getLignedecontact());
            existingAgriculteur.setType(updatedAgriculteur.getType());

            agriculteurRepository.save(existingAgriculteur);
        }else {
            throw new RuntimeException("Agriculteur with ID " + agriId + " not found");
        }
    }
	
	@Override
	public Agriculteur getAgriculteurById(Long agriculteurId) {
	    Optional<Agriculteur> agriculteurOptional = agriculteurRepository.findById(agriculteurId);
	    return agriculteurOptional.orElse(null);
	}

}





