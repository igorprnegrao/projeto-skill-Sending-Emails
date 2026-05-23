package br.com.negraoipr.MailTestImpl.controllers;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public record AgendaEnvioRequestDTO(
        @NotNull(message = "O ID do Master User é obrigatório")
        UUID masterUserId,

        @NotNull(message = "Os dados do evento são obrigatórios")
        EventoDTO evento,

        List<UUID> funcionariosIds // Se null ou vazio, envia para todos os funcionários
) {}
