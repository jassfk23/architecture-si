package tn.esprim.gestionfoyer.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprim.gestionfoyer.entities.Etudiant;
import tn.esprim.gestionfoyer.entities.Foyer;

@Repository
public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
}
