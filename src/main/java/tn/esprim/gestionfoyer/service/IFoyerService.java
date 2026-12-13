package tn.esprim.gestionfoyer.service;

import tn.esprim.gestionfoyer.entities.Foyer;

import java.util.List;

public interface IFoyerService {
    List<Foyer> retrieveAllFoyers();

    Foyer retrieveFoyer(Long foyerId);

    Foyer addFoyer(Foyer f);

    void removeFoyer(Long foyerId);

    Foyer modifyFoyer(Foyer foyer);

    Foyer ajouterFoyerEtAffecterAUniversite (Foyer foyer,Long idUniversite);
}