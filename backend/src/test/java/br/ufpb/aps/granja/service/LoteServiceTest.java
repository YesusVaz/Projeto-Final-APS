package br.ufpb.aps.granja.service;

import br.ufpb.aps.granja.Cenario;
import br.ufpb.aps.granja.Composicao;
import br.ufpb.aps.granja.model.CodigoLancamento;
import br.ufpb.aps.granja.model.Especie;
import br.ufpb.aps.granja.model.Lote;
import br.ufpb.aps.granja.model.MotivoEncerramento;
import br.ufpb.aps.granja.model.Quantidade;
import br.ufpb.aps.granja.model.StatusLote;
import br.ufpb.aps.granja.model.TipoMovimentoLote;
import br.ufpb.aps.granja.model.excecao.AcessoNegadoException;
import br.ufpb.aps.granja.model.excecao.LancamentoDuplicadoException;
import br.ufpb.aps.granja.model.excecao.LoteEncerradoException;
import br.ufpb.aps.granja.model.excecao.RegraDeNegocioException;
import br.ufpb.aps.granja.policy.AlertaMortalidade;
import br.ufpb.aps.granja.policy.CriterioAlerta;
import br.ufpb.aps.granja.policy.NivelAlerta;
import br.ufpb.aps.granja.repository.AuditoriaRepository;
import br.ufpb.aps.granja.repository.LoteRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.List;

import static br.ufpb.aps.granja.Cenario.AGORA;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoteServiceTest {

    private Cenario c;
    private LoteService lotes;

    @BeforeEach
    void preparar() {
        c = new Cenario();
        lotes = c.app.lotes();
    }

    @AfterEach
    void fechar() {
        c.close();
    }

    @Test
    void mortalidadeRegistradaEntraNoLogDeAuditoria() {
        Lote lote = cadastrar("L-1", 100);

        lotes.registrarMortalidade(c.funcionario, lote.id(), 3, "doença", codigo("M-1"), AGORA);

        // o cadastro do lote tambem entra no log, entao procura a linha da mortalidade
        List<AuditoriaRepository.Entrada> mortes = c.app.auditoria().listar().stream()
                .filter(e -> e.categoria().equals("MORTALIDADE"))
                .toList();
        assertEquals(1, mortes.size());
        assertTrue(mortes.get(0).detalhe().contains("LOT-2026-001"));
    }

    private Lote cadastrar(String codigoLancamento, int quantidadeInicial) {
        return lotes.cadastrar(c.tecnico, codigo(codigoLancamento), Especie.FRANGO_CORTE,
                Quantidade.de(quantidadeInicial), AGORA);
    }

    private static CodigoLancamento codigo(String valor) {
        return new CodigoLancamento(valor);
    }

    /** Embrulha o repositorio de lotes e falha ao gravar o movimento, depois do lote ja inserido. */
    private static LoteRepository falharEmRegistrarMovimento(LoteRepository original) {
        return (LoteRepository) Proxy.newProxyInstance(
                LoteRepository.class.getClassLoader(),
                new Class<?>[]{LoteRepository.class},
                (proxy, metodo, argumentos) -> {
                    if (metodo.getName().equals("registrarMovimento")) {
                        throw new IllegalStateException("falha simulada ao gravar o movimento");
                    }
                    try {
                        return metodo.invoke(original, argumentos);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
    }
}
