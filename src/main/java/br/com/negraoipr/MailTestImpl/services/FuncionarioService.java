package br.com.negraoipr.MailTestImpl.services;


import br.com.negraoipr.MailTestImpl.controllers.FuncionarioRequestDTO;
import br.com.negraoipr.MailTestImpl.controllers.FuncionarioResponseDTO;
import br.com.negraoipr.MailTestImpl.controllers.exceptions.ContatoAlreadyExistsException;
import br.com.negraoipr.MailTestImpl.entities.Endereco;
import br.com.negraoipr.MailTestImpl.entities.Funcionario;
import br.com.negraoipr.MailTestImpl.entities.MasterUser;
import br.com.negraoipr.MailTestImpl.repositories.FuncionarioRepository;
import br.com.negraoipr.MailTestImpl.repositories.MasterUserRepository;
import jakarta.mail.MessagingException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FuncionarioService {

    private final FuncionarioRepository funcionarioRepository;
    private final MasterUserRepository masterUserRepository;
    private final NotificacaoService notificacaoService;


    @Transactional
    public FuncionarioResponseDTO salvar(UUID masterUserId, FuncionarioRequestDTO dto) throws MessagingException {

        MasterUser masterUser = masterUserRepository.findById(masterUserId)
                .orElseThrow(() -> new EntityNotFoundException("Master User não encontrado com ID: " + masterUserId));

        String contatoLimpo = (dto.endereco().contato() != null)
                ? dto.endereco().contato().replaceAll("\\D", "") : "";

        if (funcionarioRepository.existsByEnderecoContato(contatoLimpo)) throw new ContatoAlreadyExistsException(dto.endereco().contato());
        // 1 Builder do MasterUser

        Endereco endereco = Endereco.builder()
                .contato(contatoLimpo) // Salva o contato limpo para manter consistência
                .logradouro(dto.endereco().logradouro())
                .bairro(dto.endereco().bairro())
                .cidade(dto.endereco().cidade())
                .uf(dto.endereco().uf())
                .build();

        Funcionario funcionario = Funcionario.builder()
                .primeiroNome(dto.primeiroNome())
                .ultimoNome(dto.ultimoNome())
                .email(dto.email())
                .password(dto.password())
                .dataRegistro(LocalDateTime.now())
                .endereco(endereco)
                .masterUser(masterUser) // Associação feita aqui
                .build();

        Funcionario funcionarioSalvo = funcionarioRepository.save(funcionario);
        funcionarioRepository.flush();

        notificacaoService.sendEmailBoasVindasAssessor(funcionarioSalvo);

        return new FuncionarioResponseDTO(funcionarioSalvo);
    }


}
