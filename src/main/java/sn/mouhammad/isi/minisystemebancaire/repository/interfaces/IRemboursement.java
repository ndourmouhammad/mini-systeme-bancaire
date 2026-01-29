package sn.mouhammad.isi.minisystemebancaire.repository.interfaces;

import sn.mouhammad.isi.minisystemebancaire.entity.Remboursement;
import java.util.List;

public interface IRemboursement extends ICrud<Remboursement> {
    List<Remboursement> getRemboursementsByCreditId(int creditId);
}
