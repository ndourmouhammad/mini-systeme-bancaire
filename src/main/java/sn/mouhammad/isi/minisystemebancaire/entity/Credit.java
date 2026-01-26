package sn.mouhammad.isi.minisystemebancaire.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import sn.mouhammad.isi.minisystemebancaire.enumeration.StatutCredit;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "credits")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Credit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotNull
    @Column(name = "montant", nullable = false)
    private int montant;

    @NotNull
    @Column(name = "taux_interet", nullable = false)
    private double tauxInteret;

    @NotNull
    @Column(name = "duree_mois", nullable = false)
    private int dureeMois;

    @NotNull
    @Column(name = "mensualite", nullable = false)
    private int mensualite;

    @Column(name = "date_demande", nullable = false)
    private LocalDateTime dateDemande;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutCredit statut;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    @ToString.Exclude
    private Client client;

    @OneToMany(mappedBy = "credit", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<Remboursement> remboursements = new ArrayList<>();

    @PrePersist
    public void onCreate(){
        if (dateDemande == null) dateDemande = LocalDateTime.now();
    }
    public Credit(int montant, double tauxInteret, int dureeMois, int mensualite, StatutCredit statut, Client client) {
        this.montant = montant;
        this.tauxInteret = tauxInteret;
        this.dureeMois = dureeMois;
        this.mensualite = mensualite;
        this.statut = statut;
        this.client = client;
    }

}
