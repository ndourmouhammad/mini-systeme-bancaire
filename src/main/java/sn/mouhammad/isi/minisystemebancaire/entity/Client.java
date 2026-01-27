package sn.mouhammad.isi.minisystemebancaire.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import sn.mouhammad.isi.minisystemebancaire.enumeration.StatutClient;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clients")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
    @Column(name = "nom", length = 20, nullable = false)
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(min = 2, max = 100, message = "Le prénom doit contenir entre 2 et 100 caractères")
    @Column(name = "prenom",   nullable = false, length = 50)
    private String prenom;

    @Column(name = "email", unique = true, nullable = false,  length = 50)
    @Email(message = "Format d'email invalide")
    private String email;

    @Column(name = "telephone", unique = true, nullable = false,  length = 20)
    private String telephone;

    @Column(name = "adresse", nullable = true,  length = 50)
    private String adresse;

    @Column(name = "date_inscription", nullable = false)
    private LocalDateTime date_inscription;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutClient statut;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<Compte>  comptes = new ArrayList<>();

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<Credit>  credits = new ArrayList<>();

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<TicketSupport>  ticketSupports = new ArrayList<>();



    private Client(String nom, String prenom, String email, String telephone, String adresse, LocalDateTime date_inscription, StatutClient statut) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
        this.adresse = adresse;
        this.date_inscription = date_inscription;
        this.statut = statut;
    }
}
