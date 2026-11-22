package br.ufpb.aps.granja.repository;

import java.time.LocalDateTime;
import java.util.List;

public interface AuditoriaRepository {

    void registrar(String categoria, String detalhe, LocalDateTime dataHora);

    List<Entrada> listar();

    record Entrada(long id, String categoria, String detalhe, LocalDateTime dataHora) {
    }
}
