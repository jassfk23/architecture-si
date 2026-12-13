package tn.esprim.gestionfoyer.service;

import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.entities.Reservation;
import tn.esprim.gestionfoyer.entities.TypeChambre;

import java.util.Date;
import java.util.List;

public interface IReservationService {
    List<Reservation> retrieveAllReservations();

    Reservation retrieveReservation(String reservationId);

    //Reservation addReservation(Reservation r);

    void removeReservation(String reservationId);

    Reservation modifyReservation(Reservation reservation);

    Reservation ajouterReservation(long idBloc, long cinEtudiant);

    Reservation annulerReservation(long cinEtudiant);

    List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(Date anneeUniversite, String nomUniversite);

    List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(
            String nomUniversite, TypeChambre type);
}