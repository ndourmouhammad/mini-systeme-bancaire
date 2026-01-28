package sn.mouhammad.isi.minisystemebancaire.repository.interfaces;

import sn.mouhammad.isi.minisystemebancaire.entity.Transaction;
import java.util.List;

public interface ITransaction extends ICrud<Transaction> {
    List<Transaction> getTransactionsByCompte(int compteId);
}
