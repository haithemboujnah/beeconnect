package beeconnect.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import beeconnect.entities.Agriculteur;
import beeconnect.entities.Annonce;
import beeconnect.repositories.AgriculteurRepository;
import beeconnect.repositories.AnnonceRepository;
import org.springframework.data.domain.Sort;

@Service
public class AnnonceServiceImp implements AnnonceService {

	@Autowired 
	private AnnonceRepository annonceRepository;
	
	@Autowired
	private AgriculteurRepository agriRepository;

	@Override
	public List<Annonce> getAllAnnonce() {
		return annonceRepository.findAll();
	}
	
	@Override
	public List<Annonce> getAllAnnonceByDateDesc() {
	    Sort sortByDateDesc = Sort.by(Sort.Direction.DESC, "date");
	    return annonceRepository.findAll(sortByDateDesc);
	}
	
	@Override
	public Annonce findAnnonceById(Long id) {
		Optional<Annonce> utOptional =annonceRepository.findById(id);
		if(utOptional.isEmpty()) {
			return null;	
		}else {
			return utOptional.get();
		}
		
	}
	
	
	@Override
	public Annonce createAnnonce(Annonce ann, Long id) {
	    Optional<Agriculteur> agriOptional = agriRepository.findById(id);

	    if (agriOptional.isPresent()) {
	        Agriculteur agriculteur = agriOptional.get();
	        ann.setAgriculteur(agriculteur);
	        return annonceRepository.save(ann);
	    } else {
	        return null;
	    }
	}


    @Override
    public Annonce updateAnnonce(Annonce updatedAnnonce) {
        return annonceRepository.save(updatedAnnonce);
    }

	@Override
	public void deleteAnnonce(Long id) {
		annonceRepository.deleteById(id); 
	}

	@Override
	public List<Annonce> findAnnoncesByAgriculteurId(Long agriId) {
	    return annonceRepository.findByAgriculteurAgriId(agriId);
	}

	@Override
	public Annonce getAnnonceById(Long id) {
	    return annonceRepository.findById(id).orElse(null);
	}
	
	@Override
    public List<Annonce> findAnnoncesByTitle(String title) {
        return annonceRepository.findByTitleContaining(title);
    }

}