package br.ufpb.aps.granja.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import static br.ufpb.aps.granja.model.Acao.*;

public enum Perfil {
    GESTOR(EnumSet.allOf(Acao.class)),
    TECNICO(EnumSet.of(CONSULTAR, CADASTRAR_LOTE, ENCERRAR_LOTE, REGISTRAR_BAIXA, REGISTRAR_ENTRADA_ANIMAIS)),
    FUNCIONARIO(EnumSet.of(CONSULTAR, REGISTRAR_MORTALIDADE, MOVIMENTAR_ESTOQUE, REGISTRAR_ALIMENTACAO));

    private final Set<Acao> permitidas;

    Perfil(Set<Acao> permitidas) {
        this.permitidas = Collections.unmodifiableSet(permitidas);
    }

    public boolean permite(Acao acao) {
        return permitidas.contains(acao);
    }
}
