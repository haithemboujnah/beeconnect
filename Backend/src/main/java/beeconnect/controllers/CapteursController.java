package beeconnect.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import beeconnect.entities.Capteur;
import beeconnect.service.CapteursServiceImp;

@RestController
@RequestMapping("/cap")
@CrossOrigin(origins = "http://localhost:8080")
public class CapteursController {

    @Autowired
    private CapteursServiceImp capteursService;
    
    public CapteursController(CapteursServiceImp capteursService) {
		super();
		this.capteursService = capteursService;
	}



	@PostMapping("/add/{rucheId}")
    public ResponseEntity<Capteur> addCapteurByRucheId(@PathVariable Long rucheId, @RequestBody Capteur capteur) {
        Capteur newCapteur = capteursService.addCapteur(rucheId, capteur);
        return new ResponseEntity<>(newCapteur, HttpStatus.CREATED);
    }
	
    @GetMapping("/{rucheId}")
    public List<Capteur> getCapteursByRucheId(@PathVariable Long rucheId) {
        return capteursService.findCapteursByRucheId(rucheId);
    }

    
    @GetMapping
    public List<Capteur> getAllCapteurs() {
        return capteursService.findAllCapteurs();
    }
}

