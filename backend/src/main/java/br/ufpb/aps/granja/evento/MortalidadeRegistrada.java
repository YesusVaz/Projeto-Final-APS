package br.ufpb.aps.granja.evento;

import br.ufpb.aps.granja.policy.NivelAlerta;

import java.time.LocalDateTime;

public record MortalidadeRegistrada(Long loteId, String codigoLote, int quantidade, NivelAlerta nivel,
                                    LocalDateTime dataHora) implements EventoAuditavel {

    @Override
    public String categoria() {
        return "MORTALIDADE";
    }

    @Override
    public String detalhe() {
        return "Lote " + codigoLote + ": " + quantidade + " mortes, nível " + nivel;
    }
}
