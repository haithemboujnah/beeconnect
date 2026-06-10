package beeconnect.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import beeconnect.entities.Apiculteur;
import beeconnect.repositories.ApiculteurRepository;

@Service
public class ApiculteurServiceImp implements ApiculteurService{
	
	@Autowired 
	private ApiculteurRepository apiculteurRepository;

	public ApiculteurServiceImp(ApiculteurRepository apiculteurRepository) {
		super();
		this.apiculteurRepository = apiculteurRepository;
	}


	@Override
    public Apiculteur createApiculteur(Apiculteur apiculteur) {
        
        return apiculteurRepository.save(apiculteur);
    }
	
	@Override
    public void updateApiculteurById(Long apiId, Apiculteur updatedApiculteur) {
        Optional<Apiculteur> existingApiculteurOptional = apiculteurRepository.findById(apiId);

        if (existingApiculteurOptional.isPresent()) {
            Apiculteur existingApiculteur = existingApiculteurOptional.get();

            
            existingApiculteur.setNom(updatedApiculteur.getNom());
            existingApiculteur.setPrenom(updatedApiculteur.getPrenom());
            existingApiculteur.setNumero(updatedApiculteur.getNumero());

            apiculteurRepository.save(existingApiculteur);
        }else {
            throw new RuntimeException("Apiculteur with ID " + apiId + " not found");
        }
    }
	
    public List<Apiculteur> findAllActiveApiculteurs() {
        return apiculteurRepository.findByStatus(true);
    }
	
	@Override
    public Apiculteur changeStatusToTrue(Long apiculteurId) {
        Apiculteur apiculteur = apiculteurRepository.findById(apiculteurId).orElse(null);
        
        if (apiculteur != null) {
            apiculteur.setStatus(true);
            return apiculteurRepository.save(apiculteur);
        } else {
            return null;
        }
    }
	
	@Override
    public Apiculteur changeStatusToFalse(Long apiculteurId) {
        Apiculteur apiculteur = apiculteurRepository.findById(apiculteurId).orElse(null);
        
        if (apiculteur != null) {
            apiculteur.setStatus(false);
            return apiculteurRepository.save(apiculteur);
        } else {
            return null;
        }
    }
}