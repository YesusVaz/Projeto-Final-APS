package br.ufpb.aps.granja.model;

public enum MotivoEncerramento {
    VENDA(TipoMovimentoLote.BAIXA_VENDA),
    DESCARTE(TipoMovimentoLote.BAIXA_DESCARTE),
    TRANSFERENCIA(TipoMovimentoLote.BAIXA_TRANSFERENCIA);

    private final TipoMovimentoLote tipoDeBaixa;

    MotivoEncerramento(TipoMovimentoLote tipoDeBaixa) {
        this.tipoDeBaixa = tipoDeBaixa;
    }

    public TipoMovimentoLote tipoDeBaixa() {
        return tipoDeBaixa;
    }
}
