package sn.mouhammad.isi.minisystemebancaire.repository.interfaces;

import sn.mouhammad.isi.minisystemebancaire.entity.CarteBancaire;
import java.util.List;

public interface ICarteBancaire extends ICrud<CarteBancaire> {
    List<CarteBancaire> getCartesByCompteId(int compteId);
    CarteBancaire getCarteByNumero(String numero);
}
