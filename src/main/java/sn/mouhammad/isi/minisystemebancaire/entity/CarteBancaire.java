package sn.mouhammad.isi.minisystemebancaire.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import sn.mouhammad.isi.minisystemebancaire.enumeration.StatutCarte;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "cartes_bancaires")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class CarteBancaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "numero", nullable = false, unique = true, length = 30)
    private String numero;

    @Column(name = "cvv", nullable = false, length = 4)
    @Size(min = 3, max = 4)
    private String cvv;

    @Column(name = "date_expiration", nullable = false)
    private LocalDateTime dateExpiration;

    @NotNull
    @Column(name = "solde", nullable = false)
    private int solde;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutCarte statut;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "compte_id", nullable = false)
    @ToString.Exclude
    private Compte compte;

    @NotBlank
    @Column(name = "code_pin", nullable = false, length = 10)
    private String codePin;

    public CarteBancaire(String numero, String cvv, LocalDateTime dateExpiration,
                         int solde, StatutCarte statut, Compte compte, String codePin) {
        this.numero = numero;
        this.cvv = cvv;
        this.dateExpiration = dateExpiration;
        this.solde = solde;
        this.statut = statut;
        this.compte = compte;
        this.codePin = codePin;
    }

}
