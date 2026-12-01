# Matriz de rastreabilidade — versão 3 (atualizada em 30/11/2026)

> **Branch `entrega-minima`:** esta matriz cobre só os 7 casos de uso do Núcleo (UC02, UC04, UC06, UC07, UC08, UC09 e UC13), que são os que existem no código desta branch. A matriz dos 30 casos de uso está na branch `dev`.

Liga cada regra e caso de uso à classe que o implementa e ao teste que o comprova. O backend tem **6 testes** (`mvn test`), todos passando: o mínimo pedido às equipes individuais.

**Situação:** ✅ implementado e testado · ☑️ implementado, sem teste próprio nesta branch · ✅ por construção (garantido pela estrutura do código).

Os caminhos de classe partem de `backend/src/main/java/br/ufpb/aps/granja/`; os de teste, de `backend/src/test/java/br/ufpb/aps/granja/`. Os testes são identificados por número (1 a 6), conforme a seção 3.

---

## 1. Regras de negócio → código → testes

| Regra | UC | Classe / método | Teste | Situação |
|---|---|---|---|---|
| **RN07** saldo do lote nunca negativo | UC04, UC06 | `model/Lote.aplicar`, `model/Quantidade.menos`, `SaldoInsuficienteException` | 1 | ✅ |
| **RN07** saldo do insumo nunca negativo | UC08, UC13 | `model/Insumo.aplicar`, `SaldoInsuficienteException` | — | ☑️ |
| **RN21** encerramento: motivo, baixa do saldo, irreversível | UC04 | `model/Lote.encerrar`, `MotivoEncerramento.tipoDeBaixa`, `TipoMovimentoLote` | 2 | ✅ |
| **RN05** lote encerrado não recebe movimento | UC06, UC13 | `model/Lote.aplicar` (exige lote ativo), `LoteEncerradoException` | — | ☑️ |
| **RN06r** saldo = soma algébrica do histórico | UC04, UC06 | `model/Lote.consistenteCom`, `MovimentoLote.efeitoNoSaldo` | — | ☑️ |
| **RN19** insumo inativo não recebe movimento | UC08 | `model/Insumo.aplicar`, `InsumoInativoException` | — | ☑️ |
| **UC09** alerta de estoque mínimo | UC09 | `model/Insumo.abaixoDoMinimo`, `service/EstoqueService` | — | ☑️ |
| **RN22** lançamento com código único | UC06, UC08, UC13 | `model/CodigoLancamento`, `persistencia/SqliteLancamentoRepository` (chave primária em `lancamento`), `LancamentoDuplicadoException` | — | ☑️ |
| **RN23** tudo-ou-nada | UC04, UC06, UC13 | `repository/UnidadeDeTrabalho`, `persistencia/Banco.executar` (commit e rollback) | — | ☑️ |
| **RN24** alerta por limite, política substituível | UC06 | `policy/PoliticaAlertaMortalidade`, `AlertaMortalidadeDiaria`, `AlertaMortalidadeAcumulada` (Strategy); `CriadorPoliticaAlerta`, `CriadorAlertaDiario`, `CriadorAlertaAcumulado` (Factory Method); `evento/AlertaListener` (Observer) | 3, 4 | ✅ |
| **RN15** log de auditoria imutável | UC06 | `evento/AuditoriaListener`; triggers do SQLite em `persistencia/Banco` | 4 confere a gravação; a imutabilidade não tem teste nesta branch | ☑️ |
| **RN25** autorização por perfil no serviço | todos | `model/Perfil`, `model/Acao`, `service/Autorizacao.exigir`, `AcessoNegadoException` → HTTP 403 | 6 | ✅ |
| **RN02** usuário inativo não entra; senha com bcrypt (RNF09) | UC02 | `service/AutenticacaoService` | — | ☑️ |
| **RN03** 5 tentativas erradas bloqueiam a conta | UC02 | `service/AutenticacaoService`, `ContaBloqueadaException` | — | ☑️ |
| **RN18** só o Gestor configura limites | UC06 | `Acao.CONFIGURAR_LIMITES` (exclusiva de `Perfil.GESTOR`), `service/ConfiguracaoAlertaService` | — | ☑️ |
| **RN10** alimentação baixa o estoque de ração | UC13 | `service/AlimentacaoService`, `model/RegistroAlimentacao`, `Insumo.aplicar` | 5 | ✅ |
| **RN04** código `LOT-AAAA-NNN` | UC04 | `service/GeradorCodigoLote` | 4 (confere `LOT-2026-001`) | ✅ |
| **RN16** histórico mantido 5 anos | UC04 | não há operação de exclusão de lote ou movimento | revisão de código | ✅ por construção |

---

## 2. Casos de uso → código → testes

| UC | Ator | Domínio | Serviço e controller | Teste |
|---|---|---|---|---|
| UC02 Autenticar | Todos | `Usuario`, `Perfil` | `AutenticacaoService`, `AutenticacaoController` | 6 |
| UC04 Cadastrar, consultar e encerrar lote | Técnico, Gestor | `Lote`, `Quantidade`, `Especie`, `MovimentoLote`, `MotivoEncerramento` | `LoteService`, `LoteController` | 1, 2, 4, 6 |
| UC06 Registrar mortalidade | Funcionário, Gestor | `Lote.aplicar`, `MovimentoLote`, `PoliticaAlertaMortalidade` | `LoteService.registrarMortalidade`, `BarramentoEventos` | 1, 3, 4 |
| UC07 Cadastrar insumo | Gestor | `Insumo`, `CategoriaInsumo` | `EstoqueService`, `InsumoController` | 5 (preparação) |
| UC08 Entrada e saída de estoque | Funcionário, Gestor | `Insumo.aplicar`, `MovimentoEstoque`, `TipoMovimentoEstoque`, `OrigemMovimento` | `EstoqueService`, `InsumoController` | 5 (preparação) |
| UC09 Alerta de estoque mínimo | Gestor | `Insumo.abaixoDoMinimo` | `EstoqueService` | — |
| UC13 Registrar alimentação | Funcionário, Gestor | `RegistroAlimentacao`, `Insumo.aplicar`, `Lote.aplicar` | `AlimentacaoService`, `AlimentacaoController` | 5 |

---

## 3. Testes

| Teste | Classe · método | O que comprova |
|---|---|---|
| 1 | `model/LoteTest` · `saidaMaiorQueSaldoELancaSaldoInsuficienteESemAlterarSaldo` | RN07: saldo do lote nunca negativo |
| 2 | `model/LoteTest` · `encerrarGeraBaixaDoSaldoRestanteEFechaOLote` | RN21: encerramento baixa o saldo restante |
| 3 | `policy/PoliticasDeAlertaMortalidadeTest` · `diariaClassificaExatamenteNosLimites` | RN24: política de alerta no limite exato (Strategy) |
| 4 | `service/LoteServiceTest` · `mortalidadeRegistradaEntraNoLogDeAuditoria` | UC06 de ponta a ponta, com o Observer gravando a auditoria |
| 5 | `service/AlimentacaoServiceTest` · `registroDeAlimentacaoBaixaARacaoNoEstoque` | UC13 e RN10: alimentação baixa a ração do estoque |
| 6 | `api/ApiGranjaTest` · `funcionarioNaoCadastraLoteRecebe403` | RN25: autorização por perfil na API (HTTP 403) |

---

## 4. Padrões de projeto

| Padrão (categoria GoF) | Onde | Teste |
|---|---|---|
| **Strategy** (comportamento) | `PoliticaAlertaMortalidade` com `AlertaMortalidadeDiaria` e `AlertaMortalidadeAcumulada` | 3 |
| **Factory Method** (criação) | `CriadorPoliticaAlerta` com `CriadorAlertaDiario` e `CriadorAlertaAcumulado`, escolhido em `ConfiguracaoAlertaService` pelo `CriterioAlerta` | 4 (indireto: o registro de mortalidade passa pela política criada pela fábrica) |
| **Observer** (comportamento) | `BarramentoEventos`, `OuvinteEvento`, `AuditoriaListener`, `AlertaListener` | 4 |

O mínimo das orientações pede padrões de **duas categorias diferentes**: Strategy e Observer são de comportamento, Factory Method é de criação.
