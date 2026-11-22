# Sistema de Gestão para Granjas

> **Branch `entrega-minima`: o escopo mínimo da entrega final.** Aqui está só o **Núcleo** (7 dos 30 casos de uso), reaproveitando a arquitetura, o design e os padrões do projeto. A branch `dev` é a evolução: tem os 30 casos de uso. Para ver a diferença: `git diff entrega-minima..dev --stat`.

Projeto do **Grupo 13** da disciplina de Análise e Projeto de Sistemas (APS 2026.2), UFPB Campus IV, Prof. Dr. Dorgival Netto. Autor: Yesus Lucas (equipe individual).

O sistema controla uma granja de frango de corte e de poedeiras: lotes de aves, mortalidade, estoque de insumos e alimentação. O domínio vem do AveTrack, projeto de outro grupo, revisto neste trabalho (ver [`docs/requisitos.md`](docs/requisitos.md)).

## O que tem nesta branch

| UC | Caso de uso | Quem |
|---|---|---|
| UC02 | Autenticar no sistema | todos |
| UC04 | Cadastrar lote (inclui entrada de aves, baixa e encerramento) | Técnico, Gestor |
| UC06 | Registrar mortalidade (com alerta por limite) | Funcionário, Gestor |
| UC07 | Cadastrar insumo | Gestor |
| UC08 | Registrar entrada e saída de estoque | Funcionário, Gestor |
| UC09 | Monitorar alerta de estoque mínimo | Gestor |
| UC13 | Registrar alimentação (baixa a ração do estoque) | Funcionário, Gestor |

Também entra a configuração dos limites do alerta de mortalidade (só o Gestor), porque o alerta do UC06 depende dela.

- **Backend** em Java 17 e Maven, com a API REST sobre o `HttpServer` do JDK (sem framework) e banco SQLite. Camadas: controller, service, model, policy e repository.
- **Frontend** em React 19, TypeScript, Vite e Tailwind v4, na pasta [`frontend/`](frontend/). Telas: login, início, lotes (lista e detalhe), estoque, alertas e configurações.
- **Três perfis** (Gestor, Técnico e Funcionário), com a autorização checada no serviço e não só na tela. A API responde 403 quando a ação não é permitida.
- **6 testes automatizados** no backend (o mínimo das orientações da disciplina para equipe individual). A `dev` tem a suíte completa.
- **Banco persistente** (SQLite em arquivo) e **Docker**.

### Os desafios do enunciado

| Desafio | Como é resolvido |
|---|---|
| Saldo do lote nunca negativo | RN07, no domínio e no banco (`CHECK`) |
| Nada em lote encerrado | RN05 |
| Encerrar baixa o saldo restante | RN21 |
| Saldo igual à soma do histórico | RN06r e RN23, tudo na mesma transação |
| Não repetir o mesmo lançamento | RN22, código de lançamento único |
| Alerta por limite que pode variar | RN24, padrão Strategy, com limites configuráveis |

Padrões de projeto: **Strategy** (política de alerta), **Factory Method** (criação da política) e **Observer** (barramento de eventos, auditoria e alertas). Decisões em [`docs/adr/`](docs/adr/).

## Como rodar

Precisa de JDK 17 ou mais novo, Maven e Node.js.

```bash
# testes do backend (da raiz)
mvn test

# API em http://127.0.0.1:8080/api (banco só em memória, some ao encerrar)
mvn -q -pl backend compile
mvn -q -pl backend dependency:build-classpath -Dmdep.outputFile=cp.txt
java -cp "backend/target/classes:$(cat backend/cp.txt)" br.ufpb.aps.granja.Main
```

Com a API no ar, a documentação interativa (Scalar) fica em http://127.0.0.1:8080/api/docs, e a especificação OpenAPI em `/api/openapi.json`. Na página, faça `POST /login`, copie o `token` e cole em Authorize. A página carrega o Scalar de uma CDN, então precisa de internet no navegador. No Docker, o endereço é http://localhost:3000/api/docs.

Para guardar os dados, passe o caminho de um arquivo como argumento (`... br.ufpb.aps.granja.Main granja.db`) ou use `GRANJA_DB`. Variáveis: `PORTA` (padrão 8080) e `HOST` (padrão 127.0.0.1).

Para testar com dados de exemplo (4 lotes, 6 insumos com alguns abaixo do mínimo, alimentação e mortalidade que disparam alertas), acrescente `--demo` (ou defina `GRANJA_DEMO=1`). Os dados só são criados se ainda não existir nenhum lote.

### Com Docker (banco persistente)

Precisa só do Docker. Na raiz do projeto:

```bash
docker compose up --build                 # sobe backend + frontend
GRANJA_DEMO=1 docker compose up --build   # na primeira vez, já com dados de exemplo
```

Abra http://localhost:3000 (login `gestor` / `gestor123`). O banco (`granja.db`) fica no volume `granja-dados`, então os dados continuam depois de `docker compose down` e de subir de novo. Só `docker compose down -v` apaga o volume. O backend não é exposto fora do Docker: o nginx do frontend repassa `/api` para ele.

```bash
# interface, em outro terminal
cd frontend
npm install
npm run dev     # http://localhost:5173
```

Detalhes do frontend em [`frontend/README.md`](frontend/README.md).

### Usuários de demonstração

| Login | Senha | Perfil |
|---|---|---|
| `gestor` | `gestor123` | Gestor |
| `tecnico` | `tecnico123` | Técnico |
| `funcionario` | `funcionario123` | Funcionário |

Troque as senhas antes de qualquer uso real.

## O que fica fora desta branch

Os outros 23 casos de uso (usuários e auditoria, idade e histórico do lote, fornecedores, sanidade, produção, financeiro, relatórios, backup, exportação e suporte) estão implementados na branch `dev`. Nesta, eles aparecem nos documentos só como especificação.

## Documentos

- [`docs/requisitos.md`](docs/requisitos.md): escopo, perfis, regras de negócio e limitações.
- [`docs/matriz-rastreabilidade.md`](docs/matriz-rastreabilidade.md): cada caso de uso, a classe que o implementa e os testes que o comprovam.
- [`docs/arquitetura.md`](docs/arquitetura.md) e [`docs/adr/`](docs/adr/): arquitetura em camadas e decisões.
- [`docs/uml/`](docs/uml/): diagramas.
- [`docs/uso-de-ia.md`](docs/uso-de-ia.md): como a IA foi usada no trabalho.
