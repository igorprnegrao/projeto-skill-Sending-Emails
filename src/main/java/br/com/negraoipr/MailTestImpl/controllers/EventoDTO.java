package br.com.negraoipr.MailTestImpl.controllers;

import java.time.LocalDateTime;

public record EventoDTO(
        String titulo,
        LocalDateTime dataHora,
        String local,
        String descricao
) {}
