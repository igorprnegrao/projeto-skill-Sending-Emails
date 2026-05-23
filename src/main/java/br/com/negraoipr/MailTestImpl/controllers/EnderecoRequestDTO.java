package br.com.negraoipr.MailTestImpl.controllers;

import jakarta.validation.constraints.Pattern;

public record EnderecoRequestDTO(
        @Pattern(
                regexp = "^55\\s?\\(?\\d{2}\\)?\\s?\\d{4,5}-?\\d{4}$",
                message = "Telefone inválido. O prefixo 55 é obrigatório. Exemplo: 55 (91) 98888-7777"
        )
        String contato,
        String logradouro,
        String bairro,
        String cidade,
        String uf
) {
}
