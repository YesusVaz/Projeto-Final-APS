package br.ufpb.aps.granja.evento;

import java.time.LocalDateTime;

public interface EventoAuditavel {

    String categoria();

    String detalhe();

    LocalDateTime dataHora();
}
