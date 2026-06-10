package beeconnect.service;

import java.util.List;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import beeconnect.entities.Agriculteur;
import beeconnect.entities.AnnonceFav;
import beeconnect.entities.Apiculteur;
import beeconnect.repositories.AgriculteurRepository;
import beeconnect.repositories.AnnonceFavRepository;
import beeconnect.repositories.ApiculteurRepository;

@Service
public class AnnonceFavServiceImp implements AnnonceFavService {

    @Autowired
    private AnnonceFavRepository annonceFavRepository;

    @Autowired
    private ApiculteurRepository apiculteurRepository;
    
    @Autowired
    private AgriculteurRepository agriculteurRepository;
    
    @Override
    public AnnonceFav addAnnonceFav(Long apiculteurId, Long agriculteurId, AnnonceFav annonceFav) {
        Optional<Apiculteur> optionalApiculteur = apiculteurRepository.findById(apiculteurId);
        Optional<Agriculteur> optionalAgriculteur = agriculteurRepository.findById(agriculteurId);

        if (optionalApiculteur.isPresent() && optionalAgriculteur.isPresent()) {
            Apiculteur apiculteur = optionalApiculteur.get();
            Agriculteur agriculteur = optionalAgriculteur.get();

            annonceFav.setApiculteur(apiculteur);
            annonceFav.setAgriculteur(agriculteur);

            return annonceFavRepository.save(annonceFav);
        } else {
            return null; // Or handle the case when one of the entities is not found
        }
    }

    @Override
    public AnnonceFav findAnnonceFavByAnnonceId(Long annonceId) {
        return annonceFavRepository.findByAnnonceid(annonceId);
    }

    @Override
    public void deleteAnnonceFavByAnnonceId(Long annonceid) {
        AnnonceFav annonceFav = annonceFavRepository.findByAnnonceid(annonceid);
        if (annonceFav != null) {
            annonceFavRepository.delete(annonceFav);
        }
    }

    @Override
    public AnnonceFav updateAnnonceFav(AnnonceFav updatedAnnonceFav) {
        return annonceFavRepository.save(updatedAnnonceFav);
    }

    @Override
    public List<AnnonceFav> findByApiculteurId(Long apiId) {
        return annonceFavRepository.findByApiculteurApiId(apiId);
    }
}
