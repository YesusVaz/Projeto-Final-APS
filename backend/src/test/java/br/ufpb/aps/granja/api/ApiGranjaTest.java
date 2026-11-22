package br.ufpb.aps.granja.api;

import br.ufpb.aps.granja.Cenario;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiGranjaTest {

    private static final ObjectMapper JSON = new ObjectMapper();

    private Cenario c;
    private HttpServer servidor;
    private HttpClient http;
    private String base;

    @BeforeEach
    void subir() throws IOException {
        c = new Cenario();
        ApiGranja api = new ApiGranja(c.app);
        servidor = api.iniciar(0);
        base = "http://127.0.0.1:" + servidor.getAddress().getPort() + "/api";
        http = HttpClient.newHttpClient();
    }

    @AfterEach
    void parar() {
        servidor.stop(0);
        c.close();
    }

    @Test
    void funcionarioNaoCadastraLoteRecebe403() throws Exception {
        HttpResponse<String> resposta = enviar("POST", "/lotes", "funcionario", "senha-funcionario",
                "{\"codigoLancamento\":\"L-1\",\"especie\":\"FRANGO_CORTE\",\"quantidadeInicial\":100}");

        assertEquals(403, resposta.statusCode());
    }

    // sessao: login, token e logout

    // cadastro de usuario: so gestor logado

    // cadastro publico: sem token, e sempre funcionario ativo

    private HttpResponse<String> cadastrarLote(String codigoLancamento, int quantidadeInicial) throws Exception {
        return enviar("POST", "/lotes", "tecnico", "senha-tecnico",
                "{\"codigoLancamento\":\"" + codigoLancamento + "\",\"especie\":\"FRANGO_CORTE\",\"quantidadeInicial\":"
                        + quantidadeInicial + "}");
    }

    private HttpResponse<String> login(String usuario, String senha) throws Exception {
        return enviarComToken("POST", "/login", null, JSON.writeValueAsString(Map.of("login", usuario, "senha", senha)));
    }

    private String tokenDe(String usuario, String senha) throws Exception {
        return JSON.readTree(login(usuario, senha).body()).get("token").asText();
    }

    private String corpoUsuario(String login, String perfil, boolean ativo) throws Exception {
        return JSON.writeValueAsString(Map.of("login", login, "email", login + "@granja.local",
                "nome", "Usuário " + login, "senha", "senha-" + login, "perfil", perfil, "ativo", ativo));
    }

    private String corpoPublico(String login, String email, String senha) throws Exception {
        return JSON.writeValueAsString(Map.of("login", login, "email", email, "nome", "Usuário " + login, "senha", senha));
    }

    /** Faz login antes de chamar a rota. Se o login falhar, devolve a propria resposta do login. */
    private HttpResponse<String> enviar(String metodo, String caminho, String usuario, String senha, String corpo)
            throws Exception {
        String token = null;
        if (usuario != null) {
            HttpResponse<String> resposta = login(usuario, senha);
            if (resposta.statusCode() != 200) {
                return resposta;
            }
            token = JSON.readTree(resposta.body()).get("token").asText();
        }
        return enviarComToken(metodo, caminho, token, corpo);
    }

    private HttpResponse<String> enviarComToken(String metodo, String caminho, String token, String corpo)
            throws IOException, InterruptedException {
        HttpRequest.Builder requisicao = HttpRequest.newBuilder(URI.create(base + caminho))
                .header("Content-Type", "application/json");
        if (token != null) {
            requisicao.header("Authorization", "Bearer " + token);
        }
        HttpRequest.BodyPublisher publicador = corpo == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(corpo, StandardCharsets.UTF_8);
        requisicao.method(metodo, publicador);
        return http.send(requisicao.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }
}
