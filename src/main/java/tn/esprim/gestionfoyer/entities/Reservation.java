package tn.esprim.gestionfoyer.entities;

import jakarta.persistence.*;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Reservation implements Serializable {

    @Id
    private String idReservation ;
    private String anneeUniversitaire;
    private Boolean estValid;
    @ManyToMany(cascade = CascadeType.ALL)
    private List<Etudiant> etudiants;
}
