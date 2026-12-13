package tn.esprim.gestionfoyer.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import tn.esprim.gestionfoyer.entities.Foyer;
import tn.esprim.gestionfoyer.service.FoyerServiceImpl;

import java.util.List;

@Tag(name="Gestion des foyers")
@RestController
@RequestMapping("/foyer")
public class FoyerRestController {

    @Autowired
    private FoyerServiceImpl foyerService;

    @GetMapping("/retrieve-all-foyers")
    public List<Foyer> getFoyers() {
        List<Foyer> listFoyers = foyerService.retrieveAllFoyers();
        return listFoyers;
    }

    @GetMapping("/retrieve-foyer/{foyerId}")
    public Foyer retrieveFoyer(@PathVariable Long foyerId) {
        Foyer foyer = foyerService.retrieveFoyer(foyerId);
        return foyer;
    }

    @PostMapping("/add-foyer")
    public Foyer addFoyer(@RequestBody Foyer f) {
        Foyer foyer = foyerService.addFoyer(f);
        return foyer;
    }

    @DeleteMapping("/remove-foyer/{foyerId}")
    public void removeFoyer(@PathVariable Long foyerId) {
        foyerService.removeFoyer(foyerId);
    }

    @PutMapping("/modify-foyer")
    public Foyer modifyFoyer(@RequestBody Foyer foyer) {
        return foyerService.modifyFoyer(foyer);
    }

    @PutMapping("/add-foyer-to-universite/{idUniversite}")
    public Foyer ajouterFoyerEtAffecterAUniversite(
            @RequestBody Foyer foyer,
            @PathVariable("idUniversite") Long idUniversite){
        return foyerService.ajouterFoyerEtAffecterAUniversite(foyer ,idUniversite);
    }
}