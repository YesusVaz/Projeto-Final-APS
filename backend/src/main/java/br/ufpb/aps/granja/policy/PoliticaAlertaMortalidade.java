package br.ufpb.aps.granja.policy;

public interface PoliticaAlertaMortalidade {
    NivelAlerta avaliar(ResumoMortalidade resumo);
}
