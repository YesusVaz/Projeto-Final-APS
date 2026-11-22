package br.ufpb.aps.granja;

import br.ufpb.aps.granja.model.CategoriaInsumo;
import br.ufpb.aps.granja.model.CodigoLancamento;
import br.ufpb.aps.granja.model.Especie;
import br.ufpb.aps.granja.model.Insumo;
import br.ufpb.aps.granja.model.Lote;
import br.ufpb.aps.granja.model.MotivoEncerramento;
import br.ufpb.aps.granja.model.OrigemMovimento;
import br.ufpb.aps.granja.model.Quantidade;
import br.ufpb.aps.granja.model.TipoMovimentoEstoque;
import br.ufpb.aps.granja.model.Usuario;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Random;

/**
 * Dados de exemplo para testar o Nucleo (liga com o argumento --demo ou a variavel GRANJA_DEMO=1).
 * Tudo passa pelos servicos de verdade, com as mesmas regras de sempre (saldo, perfil, codigo de lancamento),
 * so que com datas espalhadas pelas ultimas semanas.
 * So roda se ainda nao existir nenhum lote, entao reiniciar com um banco em arquivo nao duplica nada.
 */
final class DadosDeDemonstracao {

    private final Composicao.Aplicacao app;
    private final LocalDate hoje;
    private final Random acaso = new Random(2026);
    private int contador = 0;

    private Usuario gestor;
    private Usuario tecnico;
    private Usuario funcionario;

    private DadosDeDemonstracao(Composicao.Aplicacao app, LocalDate hoje) {
        this.app = app;
        this.hoje = hoje;
    }

    /** Cria os dados se o banco estiver sem lotes. Devolve true se criou. */
    static boolean semear(Composicao.Aplicacao app) {
        return semear(app, LocalDate.now());
    }

    static boolean semear(Composicao.Aplicacao app, LocalDate hoje) {
        Usuario gestor = app.usuariosRepositorio().buscarPorLogin("gestor").orElse(null);
        if (gestor == null || !app.lotes().listar(gestor).isEmpty()) {
            return false;
        }
        new DadosDeDemonstracao(app, hoje).criar();
        return true;
    }

    private void criar() {
        gestor = app.usuariosRepositorio().buscarPorLogin("gestor").orElseThrow();
        tecnico = app.usuariosRepositorio().buscarPorLogin("tecnico").orElseThrow();
        funcionario = app.usuariosRepositorio().buscarPorLogin("funcionario").orElseThrow();

        Insumos in = criarInsumos();

        Lote a = lote(Especie.FRANGO_CORTE, 2500, 38, 1);
        Lote b = lote(Especie.FRANGO_CORTE, 2000, 20, 1);
        Lote c = lote(Especie.POEDEIRA, 1200, 45, 120);
        Lote d = lote(Especie.FRANGO_CORTE, 2000, 75, 1);

        frango(a, in, 38, 2500, true);
        frango(b, in, 20, 2000, false);
        poedeira(c, in, 1200, 45);
        loteEncerrado(d, in, 75, 2000);

        ajustarEstoqueBaixo(in);
    }

    // ---------- estoque ----------

    private record Insumos(Insumo racaoInicial, Insumo racaoCrescimento, Insumo racaoPostura, Insumo newcastle,
                           Insumo antibiotico, Insumo maravalha) {
    }

    private Insumos criarInsumos() {
        var e = app.estoque();
        Insumo ri = e.cadastrarInsumo(gestor, "Ração inicial", CategoriaInsumo.RACAO, "kg", Quantidade.de(300));
        Insumo rc = e.cadastrarInsumo(gestor, "Ração de crescimento", CategoriaInsumo.RACAO, "kg", Quantidade.de(400));
        Insumo rp = e.cadastrarInsumo(gestor, "Ração de postura", CategoriaInsumo.RACAO, "kg", Quantidade.de(500));
        Insumo nc = e.cadastrarInsumo(gestor, "Vacina Newcastle", CategoriaInsumo.VACINA, "dose", Quantidade.de(1000));
        Insumo an = e.cadastrarInsumo(gestor, "Enrofloxacina 10%", CategoriaInsumo.MEDICAMENTO, "frasco", Quantidade.de(10));
        Insumo ma = e.cadastrarInsumo(gestor, "Maravalha", CategoriaInsumo.MATERIAL, "fardo", Quantidade.de(20));

        entrada(ri, 4500, 80);
        entrada(rc, 6000, 70);
        entrada(rc, 8000, 40);
        entrada(rp, 6000, 100);
        entrada(rp, 5000, 45);
        entrada(nc, 4000, 90);
        entrada(an, 30, 25);
        entrada(ma, 40, 60);
        return new Insumos(ri, rc, rp, nc, an, ma);
    }

    private void entrada(Insumo insumo, int quantidade, int diasAtras) {
        app.estoque().movimentar(gestor, insumo.id(), TipoMovimentoEstoque.ENTRADA, quantidade,
                OrigemMovimento.COMPRA, codigo(), agora(dia(diasAtras), 10));
    }

    // ---------- lotes ----------

    private Lote lote(Especie especie, int aves, int diasAtras, int idadeInicial) {
        LocalDate chegada = dia(diasAtras);
        return app.lotes().cadastrar(tecnico, codigo(), especie, Quantidade.de(aves), chegada, idadeInicial,
                agora(chegada, 7));
    }

    /** Frango de corte: racao diaria e mortes pequenas. O lote A tem um dia ruim (atencao), o B um dia critico. */
    private void frango(Lote lote, Insumos in, int dias, int aves, boolean diaRuimDeAtencao) {
        int vivas = aves;
        for (int d = dias - 1; d >= 0; d--) {
            LocalDate data = dia(d);
            int idade = dias - d;
            int mortes = 2 + acaso.nextInt(Math.max(3, aves / 200));
            if (diaRuimDeAtencao && d == 8) {
                mortes = aves * 36 / 1000; // 3,6% no dia: passa do limite de atencao
            }
            if (!diaRuimDeAtencao && d == 3) {
                mortes = aves * 70 / 1000; // 7% no dia: critico
            }
            mortes = Math.min(mortes, vivas - 1);
            app.lotes().registrarMortalidade(funcionario, lote.id(), mortes,
                    mortes > aves / 40 ? "Calor forte no galpão" : "", codigo(), agora(data, 8));
            vivas -= mortes;

            Insumo racao = idade <= 14 ? in.racaoInicial() : in.racaoCrescimento();
            int kg = Math.max(20, (int) Math.round(vivas * (idade <= 14 ? 0.03 + idade * 0.0035 : 0.09 + (idade - 14) * 0.0016)));
            app.alimentacao().registrar(funcionario, lote.id(), racao.id(), kg, data, codigo(), agora(data, 9));
        }
    }

    /** Poedeira: racao a cada dois dias e mortes raras. */
    private void poedeira(Lote lote, Insumos in, int aves, int diasComRegistro) {
        int vivas = aves;
        for (int d = diasComRegistro - 1; d >= 0; d--) {
            LocalDate data = dia(d);
            if (acaso.nextInt(4) == 0) {
                int mortes = 1 + acaso.nextInt(3);
                app.lotes().registrarMortalidade(funcionario, lote.id(), mortes, "", codigo(), agora(data, 8));
                vivas -= mortes;
            }
            if (d % 2 == 0) {
                int kg = (int) Math.round(vivas * 0.115 * 2);
                app.alimentacao().registrar(funcionario, lote.id(), in.racaoPostura().id(), kg, data, codigo(), agora(data, 9));
            }
        }
    }

    /** Lote que ja foi vendido: historico curto e encerramento (a baixa do saldo restante e automatica). */
    private void loteEncerrado(Lote lote, Insumos in, int diasDeLote, int aves) {
        int vivas = aves;
        for (int d = diasDeLote - 1; d >= 12; d -= 7) {
            LocalDate data = dia(d);
            int mortes = 8 + acaso.nextInt(20);
            app.lotes().registrarMortalidade(funcionario, lote.id(), mortes, "", codigo(), agora(data, 8));
            vivas -= mortes;
            int kg = (int) Math.round(vivas * 0.09 * 7);
            app.alimentacao().registrar(funcionario, lote.id(), in.racaoCrescimento().id(), Math.min(kg, 600), data,
                    codigo(), agora(data, 9));
        }
        LocalDate venda = dia(12);
        app.lotes().encerrar(tecnico, lote.id(), MotivoEncerramento.VENDA, codigo(), agora(venda, 15));
    }

    /** Deixa alguns insumos abaixo do minimo, para o alerta de estoque ter o que mostrar. */
    private void ajustarEstoqueBaixo(Insumos in) {
        reduzirAte(in.maravalha(), 8);
        reduzirAte(in.antibiotico(), 7);
    }

    private void reduzirAte(Insumo insumo, int alvo) {
        int saldo = app.estoque().listar(gestor).stream().filter(i -> i.id().equals(insumo.id())).findFirst()
                .orElseThrow().saldo().valor();
        if (saldo > alvo) {
            app.estoque().movimentar(funcionario, insumo.id(), TipoMovimentoEstoque.SAIDA, saldo - alvo,
                    OrigemMovimento.USO_GERAL, codigo(), agora(dia(1), 10));
        }
    }

    // ---------- utilidades ----------

    private LocalDate dia(int diasAtras) {
        return hoje.minusDays(diasAtras);
    }

    private static LocalDateTime agora(LocalDate data, int hora) {
        return data.atTime(hora, 0);
    }

    private CodigoLancamento codigo() {
        contador++;
        return new CodigoLancamento("demo-" + contador);
    }
}
