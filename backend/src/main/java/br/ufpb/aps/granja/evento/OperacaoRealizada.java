package br.ufpb.aps.granja.evento;

import java.time.LocalDateTime;

public record OperacaoRealizada(String categoria, String detalhe, LocalDateTime dataHora) implements EventoAuditavel {
}
