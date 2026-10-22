package tn.esprim.gestionfoyer.service;

import tn.esprim.gestionfoyer.entities.Chambre;

import java.util.List;

public interface IChambreService {

    public List<Chambre> retrieveAllChambres();
    public Chambre retrieveChambre(Long chambreId);
    public Chambre addChambre(Chambre chambre);
    public void removeChambre(Long chambreId);
    public Chambre modifyChambre(Chambre chambre);
}
