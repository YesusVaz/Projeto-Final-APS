package br.ufpb.aps.granja;

import br.ufpb.aps.granja.evento.AlertaListener;
import br.ufpb.aps.granja.evento.AuditoriaListener;
import br.ufpb.aps.granja.evento.BarramentoEventos;
import br.ufpb.aps.granja.evento.EventoAuditavel;
import br.ufpb.aps.granja.evento.MortalidadeRegistrada;
import br.ufpb.aps.granja.persistencia.Banco;
import br.ufpb.aps.granja.persistencia.SqliteAlertaRepository;
import br.ufpb.aps.granja.persistencia.SqliteAlimentacaoRepository;
import br.ufpb.aps.granja.persistencia.SqliteAuditoriaRepository;
import br.ufpb.aps.granja.persistencia.SqliteConfiguracaoAlertaRepository;
import br.ufpb.aps.granja.persistencia.SqliteInsumoRepository;
import br.ufpb.aps.granja.persistencia.SqliteLancamentoRepository;
import br.ufpb.aps.granja.persistencia.SqliteLoteRepository;
import br.ufpb.aps.granja.persistencia.SqliteUsuarioRepository;
import br.ufpb.aps.granja.repository.AlertaRepository;
import br.ufpb.aps.granja.repository.AlimentacaoRepository;
import br.ufpb.aps.granja.repository.AuditoriaRepository;
import br.ufpb.aps.granja.repository.ConfiguracaoAlertaRepository;
import br.ufpb.aps.granja.repository.InsumoRepository;
import br.ufpb.aps.granja.repository.LancamentoRepository;
import br.ufpb.aps.granja.repository.LoteRepository;
import br.ufpb.aps.granja.repository.UsuarioRepository;
import br.ufpb.aps.granja.service.AlimentacaoService;
import br.ufpb.aps.granja.service.AutenticacaoService;
import br.ufpb.aps.granja.service.ConfiguracaoAlertaService;
import br.ufpb.aps.granja.service.EstoqueService;
import br.ufpb.aps.granja.service.LoteService;

import java.util.function.UnaryOperator;

/**
 * Raiz de composicao (ADR-002). Monta repositorios, servicos e ouvintes pelo construtor, sem container.
 * Usada pelo Main e pelos testes. O UnaryOperator deixa embrulhar o repositorio de lotes nos testes de falha.
 */
public final class Composicao {

    public record Aplicacao(Banco banco, LoteService lotes, EstoqueService estoque, AlimentacaoService alimentacao,
                            ConfiguracaoAlertaService configuracao, AutenticacaoService autenticacao,
                            LoteRepository lotesRepositorio, InsumoRepository insumosRepositorio,
                            UsuarioRepository usuariosRepositorio, AuditoriaRepository auditoria,
                            AlertaRepository alertas) {
    }

    private Composicao() {
    }

    public static Aplicacao criar(Banco banco) {
        return criar(banco, repositorio -> repositorio);
    }

    public static Aplicacao criar(Banco banco, UnaryOperator<LoteRepository> envolverLotes) {
        LoteRepository lotesRepo = envolverLotes.apply(new SqliteLoteRepository(banco));
        InsumoRepository insumosRepo = new SqliteInsumoRepository(banco);
        UsuarioRepository usuariosRepo = new SqliteUsuarioRepository(banco);
        AlimentacaoRepository alimentacoesRepo = new SqliteAlimentacaoRepository(banco);
        LancamentoRepository lancamentosRepo = new SqliteLancamentoRepository(banco);
        AuditoriaRepository auditoria = new SqliteAuditoriaRepository(banco);
        AlertaRepository alertas = new SqliteAlertaRepository(banco);
        ConfiguracaoAlertaRepository configuracaoRepo = new SqliteConfiguracaoAlertaRepository(banco);

        // Observer: tudo que e auditavel vai pro log, e a mortalidade ainda pode gerar alerta
        BarramentoEventos eventos = new BarramentoEventos();
        eventos.inscrever(EventoAuditavel.class, new AuditoriaListener(auditoria));
        eventos.inscrever(MortalidadeRegistrada.class, new AlertaListener(alertas));

        ConfiguracaoAlertaService configuracao = new ConfiguracaoAlertaService(configuracaoRepo);
        return new Aplicacao(
                banco,
                new LoteService(banco, lotesRepo, lancamentosRepo, alertas, configuracao, eventos),
                new EstoqueService(banco, insumosRepo, lancamentosRepo),
                new AlimentacaoService(banco, lotesRepo, insumosRepo, alimentacoesRepo, lancamentosRepo),
                configuracao,
                new AutenticacaoService(usuariosRepo, eventos),
                lotesRepo,
                insumosRepo,
                usuariosRepo,
                auditoria,
                alertas);
    }
}
