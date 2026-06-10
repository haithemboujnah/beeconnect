package beeconnect.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import beeconnect.entities.Capteur;
import beeconnect.entities.Ruche;
import beeconnect.repositories.CapteursRepository;
import beeconnect.repositories.RucheRepository;

@Service
public class CapteursServiceImp implements CapteursService{

    @Autowired
    private CapteursRepository capteurRepository;
    
    @Autowired
    private RucheRepository rucheRepository;
    
    
    @Override
    public Capteur addCapteur(Long rucheId,Capteur capteur) {
        Ruche ruche = rucheRepository.findById(rucheId)
                .orElseThrow(() -> new RuntimeException("Ruche not found with id: " + rucheId));

        capteur.setRuche(ruche);

        return capteurRepository.save(capteur);
    }
    
    @Override
    public List<Capteur> findCapteursByRucheId(Long rucheId) {
        return capteurRepository.findByRucheRucheId(rucheId);
    }

    @Override
    public List<Capteur> findAllCapteurs() {
        return capteurRepository.findAll();
    }
}
