package br.ufpb.aps.granja.persistencia;

public class ErroDePersistencia extends RuntimeException {
    public ErroDePersistencia(String operacao, Throwable causa) {
        super("Falha ao " + operacao + " no banco de dados.", causa);
    }
}
