package br.com.negraoipr.MailTestImpl.services;

import br.com.negraoipr.MailTestImpl.controllers.EventoDTO;
import br.com.negraoipr.MailTestImpl.entities.Funcionario;
import br.com.negraoipr.MailTestImpl.entities.MasterUser;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.nio.charset.StandardCharsets;
import java.util.List;


@Service
@Slf4j
@RequiredArgsConstructor
public class EmailService implements NotificacaoService{


    // Componente do Spring para envio de e-mails
    private final JavaMailSender mailSender;

    // Motor de templates Thymeleaf para gerar o corpo do e-mail em HTML
    private final SpringTemplateEngine templateEngine;

    @Override
    public void sendEmailBoasVindasMasterUser(MasterUser user) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());

            Context context = new Context();
            context.setVariable("user", user);

            String htmlBody = templateEngine.process("EmailBoasVindasThymeLeaf", context);

            helper.setTo(user.getEmail());
            helper.setSubject("Bem-vindo ao PoliticBase - Seu Período de Teste Começou!");
            helper.setText(htmlBody, true);

            mailSender.send(message);
            log.info("E-mail de boas-vindas (HTML) enviado para: {}", user.getEmail());
        } catch (MessagingException e) {
            log.error("Erro ao enviar e-mail de boas-vindas para: {}", user.getEmail(), e);
        }
    }

    @Async
    @Override
    public void sendEmailAgendaEvento(MasterUser remetente, List<Funcionario> destinatarios, EventoDTO evento) {
        log.info("Iniciando envio de agenda de evento '{}' para {} funcionários.", evento.titulo(), destinatarios.size());
        
        for (Funcionario funcionario : destinatarios) {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());

                Context context = new Context();
                context.setVariable("funcionario", funcionario);
                context.setVariable("masterUser", remetente);
                context.setVariable("evento", evento);

                String htmlBody = templateEngine.process("EmailAgendaEvento", context);

                helper.setTo(funcionario.getEmail());
                helper.setSubject("Nova Agenda: " + evento.titulo());
                helper.setText(htmlBody, true);

                mailSender.send(message);
                log.info("E-mail de agenda enviado para: {}", funcionario.getEmail());

                // Delay de 1 minuto para evitar Rate Limit do Mailtrap
                Thread.sleep(60000);

            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                log.error("Thread interrompida durante o envio de e-mail.");
            } catch (Exception e) {
                log.error("Falha ao enviar e-mail de agenda para: {}", funcionario.getEmail(), e);
            }
        }
        log.info("Finalizado envio de agenda em massa.");
    }

    @Override
    public void sendEmailBoasVindasAssessor(Funcionario funcionario){

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());

            Context context = new Context();
            context.setVariable("user", funcionario);

            String htmlBody = templateEngine.process("EmailBoasVindasThymeLeaf", context);

            // 3. Configurar E-mail
            helper.setTo(funcionario.getEmail());
            helper.setSubject("Bem-vindo ao PoliticBase - Seu Período de Teste Começou!");
            helper.setText(htmlBody, true); // true indica que o conteúdo é HTML

            // 4. Enviar
            mailSender.send(message);
            log.info("E-mail de boas-vindas (HTML) enviado para: {}", funcionario.getEmail());
        } catch (MessagingException e) {
            log.error("Erro ao enviar e-mail de boas-vindas para: {}", funcionario.getEmail(), e);
        }
    }
}
