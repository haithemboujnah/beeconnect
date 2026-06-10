package beeconnect.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import beeconnect.entities.Apiculteur;
import beeconnect.entities.Ruche;
import beeconnect.repositories.ApiculteurRepository;
import beeconnect.repositories.RucheRepository;




@Service
public class RucheServiceImp implements RucheService {
	
	@Autowired 
	private RucheRepository rucheRespository;

	@Autowired
	private ApiculteurRepository apiRepository;
	
	@Override
	public List<Ruche> getAllRuche() {
		return rucheRespository.findAll();
	}
	

	@Override
	public Ruche findRucheById(Long id) {
		Optional<Ruche> utOptional =rucheRespository.findById(id);
		if(utOptional.isEmpty()) {
			return null;	
		}else {
			return utOptional.get();
		}
		
	}

	
	@Override
	public Ruche createRuche(Ruche ruche, Long id) {
	    Optional<Apiculteur> apiOptional = apiRepository.findById(id);

	    if (apiOptional.isPresent()) {
	        Apiculteur apiculteur = apiOptional.get();
	        ruche.setApiculteur(apiculteur);
	        return rucheRespository.save(ruche);
	    } else {
	        return null;
	    }
	}


	@Override
    public Ruche updateRuche(Long id, Ruche ruche) {
        Optional<Ruche> existingRucheOptional = rucheRespository.findById(id);

        if (existingRucheOptional.isPresent()) {
        	Ruche existingRuche = existingRucheOptional.get();
        	existingRuche.setNom(ruche.getNom());
        	existingRuche.setDateinstalation(ruche.getDateinstalation());
        	existingRuche.setEtat(ruche.getEtat());
            return rucheRespository.save(existingRuche);
        } else {
            return null;
        }
    }

	@Override
	public void deleteRuche(Long id) {
		rucheRespository.deleteById(id); 
	}

	@Override
    public List<Ruche> findRuchesByApiculteurId(Long apiId) {
        return rucheRespository.findByApiculteurApiId(apiId);
    }
}

