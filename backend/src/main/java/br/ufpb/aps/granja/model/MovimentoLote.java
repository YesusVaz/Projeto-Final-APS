package br.ufpb.aps.granja.model;

import java.time.LocalDateTime;
import java.util.Objects;

public record MovimentoLote(Long id,
                            Long loteId,
                            TipoMovimentoLote tipo,
                            Quantidade quantidade,
                            CodigoLancamento codigo,
                            LocalDateTime dataHora,
                            String observacao) {

    public MovimentoLote {
        Objects.requireNonNull(tipo, "tipo");
        Objects.requireNonNull(quantidade, "quantidade");
        Objects.requireNonNull(codigo, "codigo");
        Objects.requireNonNull(dataHora, "dataHora");
        if (quantidade.ehZero()) {
            throw new IllegalArgumentException("A quantidade do movimento deve ser maior que zero");
        }
    }

    public int efeitoNoSaldo() {
        return tipo.sinal() * quantidade.valor();
    }
}
