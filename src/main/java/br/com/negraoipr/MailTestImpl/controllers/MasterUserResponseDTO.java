package br.com.negraoipr.MailTestImpl.controllers;

import br.com.negraoipr.MailTestImpl.entities.MasterUser;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record MasterUserResponseDTO(

        UUID id,

        String primeiroNome,

        String ultimoNome,

        String email,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
        LocalDateTime dataRegistro,

        EnderecoResponseDTO endereco

) {
    public MasterUserResponseDTO(MasterUser masterUser){
        this(
                masterUser.getId(),
                masterUser.getPrimeiroNome(),
                masterUser.getUltimoNome(),
                masterUser.getEmail(),
                masterUser.getDataRegistro(),
                // Converte o endereço para seu respectivo DTO de resposta
                masterUser.getEndereco() != null ? new EnderecoResponseDTO(masterUser.getEndereco()) : null

        );

    }
}
