package sn.mouhammad.isi.minisystemebancaire.repository.interfaces;

import sn.mouhammad.isi.minisystemebancaire.entity.Client;

import java.util.List;

public interface IClient {
    public void insert (Client  client);
    public void delete (Client  client);
    public void update (Client  client);
    public Client getClient (int  id);
    public List<Client> getAllClients();
}
