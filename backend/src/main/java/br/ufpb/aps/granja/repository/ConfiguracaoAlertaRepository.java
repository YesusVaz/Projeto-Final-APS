package br.ufpb.aps.granja.repository;

import br.ufpb.aps.granja.policy.ConfiguracaoAlerta;

import java.util.Optional;

public interface ConfiguracaoAlertaRepository {

    Optional<ConfiguracaoAlerta> buscar();

    void salvar(ConfiguracaoAlerta configuracao);
}
