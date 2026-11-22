package br.ufpb.aps.granja.model;

public record CodigoLancamento(String valor) {
    public CodigoLancamento {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Código de lançamento é obrigatório");
        }
        valor = valor.trim();
    }
}
