
package tn.esprim.gestionfoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.entities.TypeChambre;

import java.util.List;

@Repository
public interface ChambreRepository extends JpaRepository<Chambre, Long> {

    List<Chambre> findByTypeC(TypeChambre typeC);

    List<Chambre> findByBlocNomBloc(String nomBloc);

    Chambre findByNumeroChambre(long numeroChambre);

    List<Chambre> findAllByNumeroChambreIn(List<Long> numeroChambres);

    // Keywords
    List<Chambre> findAllByBlocIdBlocAndTypeC(Long idBloc, TypeChambre typeC);

    // JPQL : chambres par nom d'universite
    @Query("SELECT c FROM Chambre c " +
            "WHERE c.bloc.foyer.universite.nomUniversite = :nom")
    List<Chambre> trouverChambreParNomUniversite(
            @Param("nom") String nomUniversite);

    // JPQL : chambres par bloc et type
    @Query("SELECT c FROM Chambre c " +
            "WHERE c.bloc.idBloc = ?1 " +
            "AND c.typeC = ?2")
    List<Chambre> trouverChambreByBlocAndType(
            long idBloc, TypeChambre typeC);

    // Partie 6 : chambres non reservees pour le Scheduler
    @Query("SELECT c FROM Chambre c " +
            "WHERE c.bloc.foyer.universite.idUniversite = :idUniv " +
            "AND NOT EXISTS (SELECT r FROM c.reservations r " +
            "WHERE r.anneeUniversitaire = :annee " +
            "AND r.estValid = true)")
    List<Chambre> trouverChambresNonReservees(
            @Param("idUniv") Long idUniversite,
            @Param("annee") String anneeUniversitaire);

    // Service 4 : chambres non reservees par universite et type
    @Query("SELECT c FROM Chambre c " +
            "WHERE c.bloc.foyer.universite.nomUniversite = :nomUniversite " +
            "AND c.typeC = :type " +
            "AND NOT EXISTS (" +
            "SELECT r FROM c.reservations r " +
            "WHERE r.anneeUniversitaire = :annee " +
            "AND r.estValid = true)")
    List<Chambre> trouverChambresNonReserveesParUniversiteEtType(
            @Param("nomUniversite") String nomUniversite,
            @Param("type") TypeChambre type,
            @Param("annee") String anneeUniversitaire);

    // Recherche d'une chambre par reservation
    @Query("SELECT c FROM Chambre c JOIN c.reservations r " +
            "WHERE r.idReservation = :idRes")
    List<Chambre> trouverChambreParReservation(
            @Param("idRes") String idReservation);
}
