package br.com.negraoipr.MailTestImpl.controllers;

import br.com.negraoipr.MailTestImpl.services.MasterUserService;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/master-users")
@RequiredArgsConstructor
public class MasterUserController {

    private final MasterUserService service;

    @PostMapping
    public ResponseEntity<MasterUserResponseDTO> create(@RequestBody @Valid MasterUserRequestDTO dto) throws MessagingException {
        MasterUserResponseDTO response = service.salvar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/agenda")
    public ResponseEntity<Void> enviarAgenda(@RequestBody @Valid AgendaEnvioRequestDTO dto) {
        service.enviarAgenda(dto);
        return ResponseEntity.accepted().build(); // Retorna 202 Accepted pois o processamento é assíncrono
    }

}
