package br.ufpb.aps.granja.repository;

import br.ufpb.aps.granja.model.CodigoLancamento;

import java.time.LocalDateTime;

public interface LancamentoRepository {

    void registrar(CodigoLancamento codigo, LocalDateTime dataHora);
}
