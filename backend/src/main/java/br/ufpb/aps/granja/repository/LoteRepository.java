package br.ufpb.aps.granja.repository;

import br.ufpb.aps.granja.model.Especie;
import br.ufpb.aps.granja.model.Lote;
import br.ufpb.aps.granja.model.MovimentoLote;
import br.ufpb.aps.granja.model.Quantidade;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoteRepository {

    Lote inserir(String codigo, Especie especie, Quantidade quantidadeInicial, LocalDate dataAlojamento,
                 int idadeInicialDias);

    Optional<Lote> buscarPorId(long id);

    List<Lote> listar();

    List<MovimentoLote> historico(long loteId);

    void registrarMovimento(MovimentoLote movimento);

    void atualizar(Lote lote);

    int contarPorAno(int ano);
}
