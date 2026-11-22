package br.ufpb.aps.granja.repository;

import br.ufpb.aps.granja.model.RegistroAlimentacao;

import java.util.List;

public interface AlimentacaoRepository {

    RegistroAlimentacao inserir(RegistroAlimentacao registro);

    List<RegistroAlimentacao> listarPorLote(long loteId);
}
