package sn.mouhammad.isi.minisystemebancaire.repository.interfaces;

import sn.mouhammad.isi.minisystemebancaire.entity.Transaction;
import java.time.LocalDateTime;
import java.util.List;

public interface ITransaction extends ICrud<Transaction> {
    List<Transaction> getTransactionsByCompte(int compteId);
    List<Transaction> getTransactionsByDateRange(LocalDateTime start, LocalDateTime end);
}
