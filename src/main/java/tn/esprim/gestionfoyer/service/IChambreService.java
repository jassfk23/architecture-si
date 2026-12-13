package tn.esprim.gestionfoyer.service;

import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.entities.TypeChambre;

import java.util.List;

public interface IChambreService {

    List<Chambre> retrieveAllChambres();
    Chambre retrieveChambre(Long chambreId);
    Chambre addChambre(Chambre chambre);
    void removeChambre(Long chambreId);
    Chambre modifyChambre(Chambre chambre);

    List<Chambre> getChambresParNomUniversite(String nomUniversite);
    List<Chambre> getChambresParBlocEtType(long idBloc, TypeChambre typeC);
    List<Chambre> getChambresParBlocEtTypeKeywords(Long idBloc, TypeChambre typeC);
}