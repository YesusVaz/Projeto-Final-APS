package br.ufpb.aps.granja.model;

import br.ufpb.aps.granja.model.excecao.LoteEncerradoException;
import br.ufpb.aps.granja.model.excecao.SaldoInsuficienteException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class LoteTest {

    private static final LocalDateTime AGORA = LocalDateTime.of(2026, 11, 12, 8, 0);

    private Lote lote;

    @BeforeEach
    void criarLote() {
        lote = new Lote(1L, "LOT-2026-001", Especie.FRANGO_CORTE, Quantidade.de(300));
    }

    private MovimentoLote saida(TipoMovimentoLote tipo, int qtd, String codigo) {
        return new MovimentoLote(null, 1L, tipo, Quantidade.de(qtd), new CodigoLancamento(codigo), AGORA,
                tipo == TipoMovimentoLote.MORTALIDADE ? "doença" : null);
    }

    @Test
    void saidaMaiorQueSaldoELancaSaldoInsuficienteESemAlterarSaldo() {
        SaldoInsuficienteException erro = assertThrows(SaldoInsuficienteException.class,
                () -> lote.aplicar(saida(TipoMovimentoLote.MORTALIDADE, 301, "M-1")));

        assertEquals(300, erro.disponivel());
        assertEquals(300, lote.saldo().valor(), "o saldo não pode mudar quando a saída é rejeitada");
    }

    @Test
    void encerrarGeraBaixaDoSaldoRestanteEFechaOLote() {
        lote.aplicar(saida(TipoMovimentoLote.MORTALIDADE, 20, "M-1"));

        Optional<MovimentoLote> baixa = lote.encerrar(MotivoEncerramento.VENDA, new CodigoLancamento("E-1"), AGORA);

        assertTrue(baixa.isPresent());
        assertEquals(TipoMovimentoLote.BAIXA_VENDA, baixa.get().tipo());
        assertEquals(280, baixa.get().quantidade().valor());
        assertEquals(StatusLote.ENCERRADO, lote.status());
        assertTrue(lote.saldo().ehZero());
    }

}
