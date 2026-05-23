package br.com.negraoipr.MailTestImpl.controllers;

import br.com.negraoipr.MailTestImpl.services.FuncionarioService;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/master-users/{masterUserId}/funcionario")
@RequiredArgsConstructor
public class FuncionarioController {

    private final FuncionarioService funcionarioService;

    @PostMapping
    public ResponseEntity<FuncionarioResponseDTO> create(
            @PathVariable UUID masterUserId,
            @RequestBody @Valid FuncionarioRequestDTO dto) throws MessagingException {
        
        FuncionarioResponseDTO response = funcionarioService.salvar(masterUserId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

}
