package sn.mouhammad.isi.minisystemebancaire.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import sn.mouhammad.isi.minisystemebancaire.enumeration.TypeCompte;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "comptes")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Compte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "numero", nullable = false, unique = true, length = 30)
    private String numero;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private TypeCompte type;

    @NotNull
    @Column(name = "solde")
    private int solde;

    @Column(name = "date_creation",  nullable = false)
    private LocalDateTime date_creation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    @ToString.Exclude
    private Client client;

    @OneToMany(mappedBy = "compteSource", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<Transaction> transactionsSource = new ArrayList<>();

    @OneToMany(mappedBy = "compteDestination", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<Transaction> transactionsDestination = new ArrayList<>();

    @OneToMany(mappedBy = "compte", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<CarteBancaire> cartes_bancaires = new ArrayList<>();

    @OneToMany(mappedBy = "compte", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<FraisBancaire> fraisBancaires = new ArrayList<>();

    @PrePersist
    public void onCreate(){
        date_creation = LocalDateTime.now();
    }

    public Compte(String numero, TypeCompte type, int solde, Client client) {
        this.numero = numero;
        this.type = type;
        this.solde = solde;
        this.client = client;
    }
}
