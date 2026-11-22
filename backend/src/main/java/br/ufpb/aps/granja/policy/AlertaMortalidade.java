package br.ufpb.aps.granja.policy;

import java.time.LocalDateTime;

public record AlertaMortalidade(Long loteId, String codigoLote, NivelAlerta nivel, LocalDateTime dataHora) {
}
