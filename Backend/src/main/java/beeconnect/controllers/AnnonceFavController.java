package beeconnect.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import beeconnect.entities.AnnonceFav;
import beeconnect.service.AnnonceFavService;

import java.util.List;

@RestController
@RequestMapping("/annonceFav")
public class AnnonceFavController {

    @Autowired
    private AnnonceFavService annonceFavService;

    
    @PostMapping("/add/{apiculteurId}/{agriculteurId}")
    public ResponseEntity<AnnonceFav> addAnnonceFav(@PathVariable("apiculteurId") Long apiculteurId, @PathVariable("agriculteurId") Long agriculteurId, @RequestBody AnnonceFav annonceFav) {

        AnnonceFav addedAnnonceFav = annonceFavService.addAnnonceFav(apiculteurId, agriculteurId, annonceFav);

        if (addedAnnonceFav != null) {
            return new ResponseEntity<>(addedAnnonceFav, HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("del/{annonceid}")
    public ResponseEntity<Void> deleteAnnonceFav(@PathVariable Long annonceid) {
        annonceFavService.deleteAnnonceFavByAnnonceId(annonceid);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/{apiId}")
    public ResponseEntity<List<AnnonceFav>> findByApiculteurId(@PathVariable Long apiId) {
        List<AnnonceFav> annonceFavs = annonceFavService.findByApiculteurId(apiId);
        return new ResponseEntity<>(annonceFavs, HttpStatus.OK);
    }
}
