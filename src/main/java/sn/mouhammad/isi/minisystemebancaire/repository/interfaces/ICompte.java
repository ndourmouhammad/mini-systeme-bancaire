package sn.mouhammad.isi.minisystemebancaire.repository.interfaces;

import sn.mouhammad.isi.minisystemebancaire.entity.Compte;

import java.util.List;

public interface ICompte extends ICrud<Compte> {
    List<Compte> getComptesByClientId(int clientId);
    Compte getCompteByNumero(String numero);
}
