package br.com.negraoipr.MailTestImpl.services;

import br.com.negraoipr.MailTestImpl.controllers.EventoDTO;
import br.com.negraoipr.MailTestImpl.entities.Funcionario;
import br.com.negraoipr.MailTestImpl.entities.MasterUser;
import jakarta.mail.MessagingException;

import java.util.List;

public interface NotificacaoService {

    void sendEmailBoasVindasMasterUser(MasterUser user) throws MessagingException;

    // Método renomeado e assinatura ajustada para o caso de uso de Agenda
    void sendEmailAgendaEvento(MasterUser remetente, List<Funcionario> destinatarios, EventoDTO evento);

    void sendEmailBoasVindasAssessor(Funcionario funcionario);
}
