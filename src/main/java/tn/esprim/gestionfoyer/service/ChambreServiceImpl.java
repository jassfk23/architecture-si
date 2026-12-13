package tn.esprim.gestionfoyer.service;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.entities.TypeChambre;
import tn.esprim.gestionfoyer.entities.Universite;
import tn.esprim.gestionfoyer.repository.ChambreRepository;
import tn.esprim.gestionfoyer.repository.UniversiteRepository;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
public class ChambreServiceImpl implements IChambreService {

    private final ChambreRepository chambreRepository;
    private final UniversiteRepository universiteRepository;

    @Override
    public List<Chambre> retrieveAllChambres() {
        return chambreRepository.findAll();
    }

    @Override
    public Chambre retrieveChambre(Long chambreId) {
        return chambreRepository.findById(chambreId).get();
    }

    @Override
    public Chambre addChambre(Chambre c) {
        return chambreRepository.save(c);
    }

    @Override
    public void removeChambre(Long chambreId) {
        chambreRepository.deleteById(chambreId);
    }

    @Override
    public Chambre modifyChambre(Chambre chambre) {
        return chambreRepository.save(chambre);
    }

    @Override
    public List<Chambre> getChambresParNomUniversite(String nomUniversite) {
        return chambreRepository.trouverChambreParNomUniversite(nomUniversite);
    }

    @Override
    public List<Chambre> getChambresParBlocEtType(long idBloc, TypeChambre typeC) {
        return chambreRepository.trouverChambreByBlocAndType(idBloc, typeC);
    }

    @Override
    public List<Chambre> getChambresParBlocEtTypeKeywords(Long idBloc, TypeChambre typeC) {
        // Solution Keywords
        return chambreRepository.findAllByBlocIdBlocAndTypeC(idBloc, typeC);
    }

    // Partie 6 : Scheduler
    @Scheduled(cron = "*/15 * * * * *")
    @Transactional
    public void listeChambresNonReservees() {
        String annee = calculerAnneeUniversitaire(LocalDate.now());
        List<Universite> universites = universiteRepository.findAll();

        if (universites.isEmpty()) {
            log.info("Aucune universite enregistree");
            return;
        }

        for (Universite u : universites) {
            log.info("Universite : {} - chambres non reservees pour {}", u.getNomUniversite(), annee);
            List<Chambre> chambres =
                    chambreRepository.trouverChambresNonReservees(u.getIdUniversite(), annee);
            if (chambres.isEmpty()) {
                log.info("   Aucune chambre non reservee");
            } else {
                chambres.forEach(c -> log.info("   Chambre n°{} type {}",
                        c.getNumeroChambre(), c.getTypeC()));
            }
            log.info("******************************");
        }
    }

    private String calculerAnneeUniversitaire(LocalDate date) {
        int debut = date.getMonthValue() >= 9 ? date.getYear() : date.getYear() - 1;
        return debut + "-" + (debut + 1);
    }
}