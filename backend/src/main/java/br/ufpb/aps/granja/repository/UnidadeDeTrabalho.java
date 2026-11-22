package br.ufpb.aps.granja.repository;

import java.util.function.Supplier;

public interface UnidadeDeTrabalho {
    <T> T executar(Supplier<T> trabalho);
}
