package tn.esprim.gestionfoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprim.gestionfoyer.entities.Reservation;

import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, String> {

    // Service 1 : réservation valide d'un étudiant
    @Query("SELECT r FROM Reservation r JOIN r.etudiants e " +
            "WHERE e.cin = :cin AND r.estValid = true")
    List<Reservation> trouverReservationValideParCin(@Param("cin") long cin);

    @Query("SELECT r FROM Chambre c JOIN c.reservations r " +
            "WHERE c.bloc.foyer.universite.nomUniversite = :nom " +
            "AND r.anneeUniversitaire = :annee")
    List<Reservation> trouverReservationsParAnneeEtUniversite(@Param("annee") String annee,
                                                              @Param("nom") String nomUniversite);
}