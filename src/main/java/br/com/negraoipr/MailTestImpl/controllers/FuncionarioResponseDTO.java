package br.com.negraoipr.MailTestImpl.controllers;

import br.com.negraoipr.MailTestImpl.entities.Funcionario;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;

public record FuncionarioResponseDTO(
        UUID id,

        String primeiroNome,

        String ultimoNome,

        String email,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
        LocalDateTime dataRegistro,

        EnderecoResponseDTO endereco
) {
    public FuncionarioResponseDTO(Funcionario funcionario) {
        this(
                funcionario.getId(),
                funcionario.getPrimeiroNome(),
                funcionario.getUltimoNome(),
                funcionario.getEmail(),
                funcionario.getDataRegistro(),
                // Converte o endereço para seu respectivo DTO de resposta
                funcionario.getEndereco() != null ? new EnderecoResponseDTO(funcionario.getEndereco()) : null

        );
    }
}
