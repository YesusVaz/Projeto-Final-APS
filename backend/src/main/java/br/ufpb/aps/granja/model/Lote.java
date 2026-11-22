package br.ufpb.aps.granja.model;

import br.ufpb.aps.granja.model.excecao.LoteEncerradoException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Lote {

    private final Long id;
    private final String codigo;
    private final Especie especie;
    private final Quantidade quantidadeInicial;
    private final LocalDate dataAlojamento;
    private final int idadeInicialDias;
    private Quantidade saldo;
    private StatusLote status;

    public Lote(Long id, String codigo, Especie especie, Quantidade quantidadeInicial) {
        this(id, codigo, especie, quantidadeInicial, LocalDate.now(), 0);
    }

    public Lote(Long id, String codigo, Especie especie, Quantidade quantidadeInicial,
                LocalDate dataAlojamento, int idadeInicialDias) {
        this.id = id;
        this.codigo = Objects.requireNonNull(codigo, "codigo");
        this.especie = Objects.requireNonNull(especie, "especie");
        this.quantidadeInicial = Objects.requireNonNull(quantidadeInicial, "quantidadeInicial");
        if (quantidadeInicial.ehZero()) {
            throw new IllegalArgumentException("A quantidade inicial deve ser maior que zero");
        }
        this.dataAlojamento = Objects.requireNonNull(dataAlojamento, "dataAlojamento");
        if (idadeInicialDias < 0) {
            throw new IllegalArgumentException("A idade inicial não pode ser negativa");
        }
        this.idadeInicialDias = idadeInicialDias;
        this.saldo = quantidadeInicial;
        this.status = StatusLote.ATIVO;
    }

    public static Lote reconstituir(Long id, String codigo, Especie especie, Quantidade quantidadeInicial,
                                    LocalDate dataAlojamento, int idadeInicialDias,
                                    Quantidade saldo, StatusLote status) {
        Lote lote = new Lote(id, codigo, especie, quantidadeInicial, dataAlojamento, idadeInicialDias);
        lote.saldo = saldo;
        lote.status = status;
        return lote;
    }

    public MovimentoLote movimentoInicial(CodigoLancamento codigoLancamento, LocalDateTime agora) {
        return new MovimentoLote(null, id, TipoMovimentoLote.ENTRADA_INICIAL, quantidadeInicial, codigoLancamento, agora, null);
    }

    public void aplicar(MovimentoLote movimento) {
        exigirAtivo();
        if (movimento.tipo() == TipoMovimentoLote.ENTRADA_INICIAL) {
            throw new IllegalArgumentException("ENTRADA_INICIAL só existe no cadastro do lote");
        }
        saldo = movimento.tipo().sinal() > 0
                ? saldo.mais(movimento.quantidade())
                : saldo.menos(movimento.quantidade());
    }

    public Optional<MovimentoLote> encerrar(MotivoEncerramento motivo, CodigoLancamento codigoLancamento, LocalDateTime agora) {
        exigirAtivo();
        Optional<MovimentoLote> baixa = saldo.ehZero()
                ? Optional.empty()
                : Optional.of(new MovimentoLote(null, id, motivo.tipoDeBaixa(), saldo, codigoLancamento, agora,
                        "Encerramento do lote: " + motivo));
        saldo = Quantidade.ZERO;
        status = StatusLote.ENCERRADO;
        return baixa;
    }

    public boolean consistenteCom(List<MovimentoLote> historico) {
        int soma = historico.stream().mapToInt(MovimentoLote::efeitoNoSaldo).sum();
        return soma == saldo.valor();
    }

    public int idadeEmDias(LocalDate dia) {
        if (dia.isBefore(dataAlojamento)) {
            throw new IllegalArgumentException("A data consultada é anterior ao alojamento do lote.");
        }
        return idadeInicialDias + (int) ChronoUnit.DAYS.between(dataAlojamento, dia);
    }

    public void exigirAtivo() {
        if (!estaAtivo()) {
            throw new LoteEncerradoException(codigo);
        }
    }

    public boolean estaAtivo() {
        return status == StatusLote.ATIVO;
    }

    public Long id() { return id; }
    public String codigo() { return codigo; }
    public Especie especie() { return especie; }
    public Quantidade quantidadeInicial() { return quantidadeInicial; }
    public LocalDate dataAlojamento() { return dataAlojamento; }
    public int idadeInicialDias() { return idadeInicialDias; }
    public Quantidade saldo() { return saldo; }
    public StatusLote status() { return status; }
}
