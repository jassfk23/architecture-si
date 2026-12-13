package tn.esprim.gestionfoyer.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprim.gestionfoyer.entities.Bloc;
import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.entities.Etudiant;
import tn.esprim.gestionfoyer.entities.Reservation;
import tn.esprim.gestionfoyer.entities.TypeChambre;
import tn.esprim.gestionfoyer.repository.BlocRepository;
import tn.esprim.gestionfoyer.repository.ChambreRepository;
import tn.esprim.gestionfoyer.repository.EtudiantRepository;
import tn.esprim.gestionfoyer.repository.ReservationRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@AllArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final ReservationRepository reservationRepository;
    private final ChambreRepository chambreRepository;
    private final BlocRepository blocRepository;
    private final EtudiantRepository etudiantRepository;

    @Override
    public List<Reservation> retrieveAllReservations() {
        return reservationRepository.findAll();
    }

    @Override
    public Reservation retrieveReservation(String reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new EntityNotFoundException("Reservation introuvable : " + reservationId));
    }

    @Override
    public void removeReservation(String reservationId) {
        reservationRepository.deleteById(reservationId);
    }

    @Override
    public Reservation modifyReservation(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    // ===== Service 1 =====
    @Override
    @Transactional
    public Reservation ajouterReservation(long idBloc, long cinEtudiant) {
        Bloc bloc = blocRepository.findById(idBloc)
                .orElseThrow(() -> new EntityNotFoundException("Bloc introuvable : " + idBloc));

        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant)
                .orElseThrow(() -> new EntityNotFoundException("Etudiant introuvable, cin : " + cinEtudiant));

        String anneeUniversitaire = calculerAnneeUniversitaire(LocalDate.now());

        // un étudiant ne peut avoir qu'une seule réservation valide
        if (!reservationRepository.trouverReservationValideParCin(cinEtudiant).isEmpty()) {
            throw new IllegalStateException("L'etudiant a deja une reservation valide.");
        }

        // première chambre dont la capacité maximale n'est pas atteinte
        Chambre chambre = bloc.getChambres().stream()
                .filter(c -> placesOccupees(c, anneeUniversitaire) < capacite(c.getTypeC()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Aucune chambre disponible dans le bloc " + bloc.getNomBloc()));

        // format : numChambre-nomBloc-anneeUniversitaire
        String idReservation = chambre.getNumeroChambre()
                + "-" + bloc.getNomBloc()
                + "-" + anneeUniversitaire;

        Reservation reservation = reservationRepository.findById(idReservation).orElse(null);
        if (reservation == null) {
            reservation = new Reservation();
            reservation.setIdReservation(idReservation);
            reservation.setAnneeUniversitaire(anneeUniversitaire);
            reservation.setEtudiants(new ArrayList<>());
        }
        reservation.setEstValid(true);
        if (reservation.getEtudiants() == null) {
            reservation.setEtudiants(new ArrayList<>());
        }
        reservation.getEtudiants().add(etudiant);
        reservation = reservationRepository.save(reservation);

        // rattacher la réservation à la chambre si ce n'est pas déjà fait
        if (chambre.getReservations() == null) {
            chambre.setReservations(new ArrayList<>());
        }
        final String idRes = idReservation;
        boolean dejaLiee = chambre.getReservations().stream()
                .anyMatch(r -> r.getIdReservation().equals(idRes));
        if (!dejaLiee) {
            chambre.getReservations().add(reservation);
            chambreRepository.save(chambre);
        }
        return reservation;
    }

    // ===== Service 2 =====
    @Override
    @Transactional
    public Reservation annulerReservation(long cinEtudiant) {
        etudiantRepository.findByCin(cinEtudiant)
                .orElseThrow(() -> new EntityNotFoundException("Etudiant introuvable, cin : " + cinEtudiant));

        Reservation reservation = reservationRepository.trouverReservationValideParCin(cinEtudiant)
                .stream().findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Aucune reservation valide pour le cin : " + cinEtudiant));

        // 1. désaffecter l'étudiant
        reservation.getEtudiants().removeIf(e -> e.getCin() == cinEtudiant);

        // 2. s'il ne reste plus personne : réservation annulée et chambre libérée
        if (reservation.getEtudiants().isEmpty()) {
            reservation.setEstValid(false);

            String idRes = reservation.getIdReservation();
            for (Chambre chambre : chambreRepository.trouverChambreParReservation(idRes)) {
                chambre.getReservations().removeIf(r -> r.getIdReservation().equals(idRes));
                chambreRepository.save(chambre);
            }
        }
        return reservationRepository.save(reservation);
    }

    // ===== Service 3 =====
    @Override
    public List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(
            Date anneeUniversite, String nomUniversite) {
        LocalDate date = anneeUniversite.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        String annee = calculerAnneeUniversitaire(date);
        return reservationRepository.trouverReservationsParAnneeEtUniversite(annee, nomUniversite);
    }

    private String calculerAnneeUniversitaire(LocalDate date) {
        int debut = date.getMonthValue() >= 9 ? date.getYear() : date.getYear() - 1;
        return debut + "-" + (debut + 1);
    }

    private long placesOccupees(Chambre chambre, String anneeUniversitaire) {
        if (chambre.getReservations() == null) {
            return 0;
        }
        return chambre.getReservations().stream()
                .filter(r -> anneeUniversitaire.equals(r.getAnneeUniversitaire())
                        && Boolean.TRUE.equals(r.getEstValid()))
                .mapToLong(r -> r.getEtudiants() == null ? 0 : r.getEtudiants().size())
                .sum();
    }

    // ===== Service 4 =====
    @Override
    public List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(
            String nomUniversite, TypeChambre type) {

        String anneeUniversitaire = calculerAnneeUniversitaire(LocalDate.now());

        return chambreRepository.trouverChambresNonReserveesParUniversiteEtType(
                nomUniversite, type, anneeUniversitaire);
    }

    private int capacite(TypeChambre type) {
        return switch (type) {
            case SIMPLE -> 1;
            case DOUBLE -> 2;
            case TRIPLE -> 3;
        };
    }
}