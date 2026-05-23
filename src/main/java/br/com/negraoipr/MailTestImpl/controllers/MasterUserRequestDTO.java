package br.com.negraoipr.MailTestImpl.controllers;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record MasterUserRequestDTO(
        @NotBlank(message = "O nome não pode estar em branco")
        @Size(min = 3, max = 50, message = "O nome deve ter entre 3 e 100 caracteres")
        String primeiroNome,

        @NotBlank(message = "O sobrenome não pode estar em branco")
        @Size(min = 3, max = 50, message = "O nome deve ter entre 3 e 100 caracteres")
        String ultimoNome,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "O e-mail deve ser válido")
        String email,

        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 8, message = "A senha deve ter no mínimo 8 caracteres")
        String password,

        @Valid
        @NotNull
        EnderecoRequestDTO endereco
) {
}
