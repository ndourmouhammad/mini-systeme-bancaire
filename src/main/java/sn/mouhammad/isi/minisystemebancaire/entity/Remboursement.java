package sn.mouhammad.isi.minisystemebancaire.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "remboursements")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Remboursement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotNull
    @Column(name = "montant", nullable = false)
    private int montant;

    @Column(name = "date", nullable = false)
    private LocalDateTime date;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "credit_id", nullable = false)
    @ToString.Exclude
    private Credit credit;

    @PrePersist
    public void onCreate(){
        if (date == null) date = LocalDateTime.now();
    }
    public Remboursement(int montant, Credit credit) {
        this.montant = montant;
        this.credit = credit;
    }

}
