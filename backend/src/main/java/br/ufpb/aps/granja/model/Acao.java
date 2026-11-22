package br.ufpb.aps.granja.model;

/** Acoes que passam pela checagem de perfil (RN25). */
public enum Acao {
    CONSULTAR,
    CADASTRAR_LOTE,
    ENCERRAR_LOTE,
    /** Venda, descarte ou transferencia de parte do lote, sem encerrar. */
    REGISTRAR_BAIXA,
    /** Acrescentar animais a um lote que ja existe. */
    REGISTRAR_ENTRADA_ANIMAIS,
    REGISTRAR_MORTALIDADE,
    CADASTRAR_INSUMO,
    MOVIMENTAR_ESTOQUE,
    CONSULTAR_ALERTAS_ESTOQUE,
    REGISTRAR_ALIMENTACAO,
    CONFIGURAR_LIMITES
}
