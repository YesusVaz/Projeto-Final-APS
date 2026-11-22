package br.ufpb.aps.granja.policy;

public record ConfiguracaoAlerta(CriterioAlerta criterio, double atencao, double critico) {
    public ConfiguracaoAlerta {
        if (criterio == null) {
            throw new IllegalArgumentException("Critério de alerta é obrigatório.");
        }
    }
}
