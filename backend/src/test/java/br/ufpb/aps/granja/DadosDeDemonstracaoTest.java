package br.ufpb.aps.granja;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.ufpb.aps.granja.model.Usuario;
import br.ufpb.aps.granja.persistencia.Banco;

import org.junit.jupiter.api.Test;

/** Os dados de exemplo passam pelas regras de verdade: se uma regra recusar algum, o teste quebra. */
class DadosDeDemonstracaoTest {

    private Composicao.Aplicacao novaAplicacao() {
        Composicao.Aplicacao app = Composicao.criar(Banco.memoria());
        UsuariosDeDemonstracao.semear(app);
        return app;
    }

    @Test
    void criaOsDadosEResultaEmAlertas() {
        Composicao.Aplicacao app = novaAplicacao();
        Usuario gestor = app.usuariosRepositorio().buscarPorLogin("gestor").orElseThrow();

        assertTrue(DadosDeDemonstracao.semear(app));

        var lotes = app.lotes().listar(gestor);
        assertEquals(4, lotes.size());
        assertEquals(1, lotes.stream().filter(l -> !l.estaAtivo()).count(), "um lote ja vendido");

        assertTrue(app.estoque().alertasDeEstoque(gestor).size() >= 2, "ha insumos abaixo do minimo");
        assertTrue(app.lotes().alertas(gestor).size() >= 2, "ha alertas de mortalidade");
    }

    @Test
    void naoDuplicaQuandoJaTemLotes() {
        Composicao.Aplicacao app = novaAplicacao();
        assertTrue(DadosDeDemonstracao.semear(app));
        assertFalse(DadosDeDemonstracao.semear(app));
    }
}
