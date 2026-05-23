package br.com.negraoipr.MailTestImpl.services;

import br.com.negraoipr.MailTestImpl.controllers.AgendaEnvioRequestDTO;
import br.com.negraoipr.MailTestImpl.controllers.MasterUserRequestDTO;
import br.com.negraoipr.MailTestImpl.controllers.MasterUserResponseDTO;
import br.com.negraoipr.MailTestImpl.controllers.exceptions.ContatoAlreadyExistsException;
import br.com.negraoipr.MailTestImpl.entities.*;
import br.com.negraoipr.MailTestImpl.repositories.FuncionarioRepository;
import br.com.negraoipr.MailTestImpl.repositories.MasterUserRepository;
import jakarta.mail.MessagingException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MasterUserService {

    private final MasterUserRepository repository;
    private final FuncionarioRepository funcionarioRepository;
    private final NotificacaoService notificacaoService;


    @Transactional
    public MasterUserResponseDTO salvar(MasterUserRequestDTO dto) throws MessagingException {
        String contatoLimpo = (dto.endereco().contato() != null)
                ? dto.endereco().contato().replaceAll("\\D", "") : "";

        if (repository.existsByEnderecoContato(contatoLimpo)) throw new ContatoAlreadyExistsException(dto.endereco().contato());
        // 1 Builder do MasterUser
        Endereco endereco = Endereco.builder()
                .contato(contatoLimpo) // Salva o contato limpo para manter consistência
                .logradouro(dto.endereco().logradouro())
                .bairro(dto.endereco().bairro())
                .cidade(dto.endereco().cidade())
                .uf(dto.endereco().uf())
                .build();


        // 2 Builder do MasterUser
        MasterUser masterUser = MasterUser.builder()
                .primeiroNome(dto.primeiroNome())
                .ultimoNome(dto.ultimoNome())
                .email(dto.email())
                .password(dto.password())
                .dataRegistro(LocalDateTime.now())
                .endereco(endereco)
                .build();

        // 6. Persistência do Usuário
        MasterUser masterUserSalvo = repository.save(masterUser);
        repository.flush(); // Força a persistência para validar constraints do banco antes de enviar e-mail


        notificacaoService.sendEmailBoasVindasMasterUser(masterUserSalvo);


        return new MasterUserResponseDTO(masterUserSalvo);
    }

    @Transactional(readOnly = true)
    public void enviarAgenda(AgendaEnvioRequestDTO dto) {
        MasterUser masterUser = repository.findById(dto.masterUserId())
                .orElseThrow(() -> new EntityNotFoundException("MasterUser não encontrado com ID: " + dto.masterUserId()));

        List<Funcionario> destinatarios;

        if (dto.funcionariosIds() != null && !dto.funcionariosIds().isEmpty()) {
            // Se IDs específicos foram passados, busca eles (idealmente deveria validar se pertencem ao MasterUser também)
            destinatarios = funcionarioRepository.findAllById(dto.funcionariosIds());
        } else {
            // Se nenhum ID foi passado, busca TODOS os funcionários DESTE MasterUser
            destinatarios = funcionarioRepository.findAllByMasterUserId(masterUser.getId());
        }

        log.info("Encontrados {} funcionários para o MasterUser {}", destinatarios.size(), masterUser.getId());

        if (destinatarios.isEmpty()) {
            log.warn("Nenhum funcionário encontrado para envio da agenda do MasterUser: {}", masterUser.getId());
            return;
        }

        notificacaoService.sendEmailAgendaEvento(masterUser, destinatarios, dto.evento());
    }

}
