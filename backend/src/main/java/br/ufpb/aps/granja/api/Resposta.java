package br.ufpb.aps.granja.api;

record Resposta(int status, Object corpo) {

    record Arquivo(String nome, String tipo, byte[] bytes) {
    }

    static Resposta arquivo(String nome, String tipo, byte[] bytes) {
        return new Resposta(200, new Arquivo(nome, tipo, bytes));
    }

    static Resposta ok(Object corpo) {
        return new Resposta(200, corpo);
    }

    static Resposta criado(Object corpo) {
        return new Resposta(201, corpo);
    }
}
