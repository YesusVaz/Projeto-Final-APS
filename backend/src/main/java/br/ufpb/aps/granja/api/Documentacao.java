package br.ufpb.aps.granja.api;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;

final class Documentacao {

    private Documentacao() {
    }

    static void registrar(HttpServer servidor) {
        byte[] pagina = ler("/docs/index.html");
        byte[] especificacao = ler("/docs/openapi.json");
        servidor.createContext("/api/docs", ex -> responder(ex, "text/html; charset=utf-8", pagina));
        servidor.createContext("/api/openapi.json", ex -> responder(ex, "application/json; charset=utf-8", especificacao));
    }

    private static byte[] ler(String recurso) {
        try (InputStream entrada = Documentacao.class.getResourceAsStream(recurso)) {
            if (entrada == null) {
                throw new IllegalStateException("Recurso ausente: " + recurso);
            }
            return entrada.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void responder(HttpExchange ex, String tipo, byte[] corpo) throws IOException {
        if (!"GET".equals(ex.getRequestMethod())) {
            Http.enviar(ex, 405, TratadorDeErros.erro("Método não permitido para esta rota."));
            return;
        }
        ex.getResponseHeaders().set("Content-Type", tipo);
        ex.sendResponseHeaders(200, corpo.length);
        try (OutputStream saida = ex.getResponseBody()) {
            saida.write(corpo);
        }
    }
}
