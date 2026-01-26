package sn.mouhammad.isi.minisystemebancaire.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import sn.mouhammad.isi.minisystemebancaire.enumeration.TypeFrais;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "frais_bancaires")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class FraisBancaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "compte_id", nullable = false)
    @ToString.Exclude
    private Compte compte;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private TypeFrais type;

    @NotNull
    @Column(name = "montant", nullable = false)
    private int montant;

    @Column(name = "date_application", nullable = false)
    private LocalDateTime dateApplication;

    @PrePersist
    public void onCreate(){
        if (dateApplication == null) dateApplication = LocalDateTime.now();
    }
    public FraisBancaire(Compte compte, TypeFrais type, int montant) {
        this.compte = compte;
        this.type = type;
        this.montant = montant;
    }

}
