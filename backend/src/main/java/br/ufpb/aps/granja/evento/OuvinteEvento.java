package br.ufpb.aps.granja.evento;

@FunctionalInterface
public interface OuvinteEvento<E> {
    void ouvir(E evento);
}
