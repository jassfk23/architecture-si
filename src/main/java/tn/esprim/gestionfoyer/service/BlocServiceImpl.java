package tn.esprim.gestionfoyer.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprim.gestionfoyer.entities.Bloc;
import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.repository.BlocRepository;
import tn.esprim.gestionfoyer.repository.ChambreRepository;

import java.util.HashSet;
import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
public class BlocServiceImpl implements IBlocService {

    private final BlocRepository blocRepository;
    private final ChambreRepository chambreRepository;

    @Override
    @Transactional
    public Bloc affecterChambresABloc(List<Long> numChambres, Long idBloc) {
        Bloc bloc = blocRepository.findById(idBloc)
                .orElseThrow(() -> new EntityNotFoundException("Bloc introuvable : " + idBloc));

        List<Chambre> chambres = chambreRepository.findAllByNumeroChambreIn(numChambres);

        if (chambres.size() != new HashSet<>(numChambres).size()) {
            throw new IllegalStateException("Une ou plusieurs chambres sont introuvables.");
        }

        for (Chambre chambre : chambres) {
            if (chambre.getBloc() != null
                    && !chambre.getBloc().getIdBloc().equals(idBloc)) {
                throw new IllegalStateException(
                        "La chambre " + chambre.getNumeroChambre()
                                + " est deja affectee a un autre bloc.");
            }
        }

        for (Chambre chambre : chambres) {
            chambre.setBloc(bloc);
        }

        return bloc;
    }

    @Override
    @Transactional
    public List<Bloc> retrieveAllBlocs() {
        return blocRepository.findAll();
    }

    @Override
    public Bloc retrieveBloc(Long blocId) {
        return blocRepository.findById(blocId)
                .orElseThrow(() -> new EntityNotFoundException("Bloc introuvable : " + blocId));
    }

    @Override
    public Bloc addBloc(Bloc b) {
        return blocRepository.save(b);
    }

    @Override
    public void removeBloc(Long blocId) {
        blocRepository.deleteById(blocId);
    }

    @Override
    public Bloc modifyBloc(Bloc bloc) {
        return blocRepository.save(bloc);
    }

    @Scheduled(cron = "*/15 * * * * *")
    @Transactional
    public void listeChabresParBloc() {
        List<Bloc> blocs = blocRepository.findAll();
        if (blocs.isEmpty()) {
            log.info("Aucun bloc enregistre dans la base de donnees");
            return;
        }
        for (Bloc bloc : blocs) {
            log.info("Bloc => {} ayant une capacite {}", bloc.getNomBloc(), bloc.getCapaciteBloc());
            if (bloc.getChambres() == null || bloc.getChambres().isEmpty()) {
                log.info("Pas de chambre disponible dans ce bloc");
            } else {
                log.info("La liste des chambres pour ce bloc :");
                bloc.getChambres().forEach(chambre ->
                        log.info("NumChambre: {} type: {}", chambre.getNumeroChambre(), chambre.getTypeC()));
            }
            log.info("******************************");
        }
    }
}