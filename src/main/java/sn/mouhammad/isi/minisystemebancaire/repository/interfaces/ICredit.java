package sn.mouhammad.isi.minisystemebancaire.repository.interfaces;

import sn.mouhammad.isi.minisystemebancaire.entity.Credit;
import java.util.List;

public interface ICredit extends ICrud<Credit> {
    List<Credit> getCreditsByClientId(int clientId);
}
