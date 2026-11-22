package br.ufpb.aps.granja.api;

import br.ufpb.aps.granja.api.dto.SessaoDto;
import br.ufpb.aps.granja.service.AutenticacaoService;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.Collections;
import java.util.List;

import static br.ufpb.aps.granja.api.CorpoJson.senha;
import static br.ufpb.aps.granja.api.CorpoJson.texto;

/** Login e logout (UC02). O login e a unica rota sem token. */
final class AutenticacaoController implements Controller {

    private final AutenticacaoService autenticacao;

    AutenticacaoController(AutenticacaoService autenticacao) {
        this.autenticacao = autenticacao;
    }

    @Override
    public List<Rota> rotas() {
        return List.of(
                Rota.postPublica("/api/login", this::login),
                Rota.post("/api/logout", this::logout));
    }

    private Resposta login(Requisicao r) {
        JsonNode c = r.corpo();
        return Resposta.ok(SessaoDto.de(autenticacao.entrar(texto(c, "login"), senha(c))));
    }

    private Resposta logout(Requisicao r) {
        autenticacao.sair(r.token());
        return Resposta.ok(Collections.singletonMap("mensagem", "Sessão encerrada."));
    }
}
