package br.ufpb.aps.granja.service;

public final class GeradorCodigoLote {

    private GeradorCodigoLote() {
    }

    public static String gerar(int ano, int sequencial) {
        if (sequencial < 1) {
            throw new IllegalArgumentException("O sequencial começa em 1.");
        }
        return String.format("LOT-%d-%03d", ano, sequencial);
    }
}
