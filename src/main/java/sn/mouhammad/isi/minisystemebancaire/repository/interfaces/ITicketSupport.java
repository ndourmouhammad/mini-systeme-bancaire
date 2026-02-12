package sn.mouhammad.isi.minisystemebancaire.repository.interfaces;

import sn.mouhammad.isi.minisystemebancaire.entity.TicketSupport;

import java.util.List;

public interface ITicketSupport extends ICrud<TicketSupport> {
    List<TicketSupport> getTicketsByClientId(int clientId);
}
