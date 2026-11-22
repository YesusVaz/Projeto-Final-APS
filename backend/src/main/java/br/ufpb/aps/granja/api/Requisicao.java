package br.ufpb.aps.granja.api;

import br.ufpb.aps.granja.model.Usuario;
import com.fasterxml.jackson.databind.JsonNode;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

record Requisicao(Usuario usuario, String token, List<String> parametros, JsonNode corpo,
                  Map<String, String> consulta) {

    long id() {
        return Long.parseLong(parametros.get(0));
    }

    LocalDate dataDaConsulta(String nome) {
        String valor = consulta.get(nome);
        if (valor == null || valor.isBlank()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(valor.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Parâmetro " + nome + " deve ser uma data no formato AAAA-MM-DD.");
        }
    }
}
