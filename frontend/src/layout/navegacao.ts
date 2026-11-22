import type { Perfil } from '../api/http'
import { permite, type Acao } from '../sessao/permissoes'
import type { NomeIcone } from '../ui'

export type IdNav = 'inicio' | 'lotes' | 'estoque' | 'alertas'

type ItemNavegacao = {
  id: IdNav
  rotulo: string
  icone: NomeIcone
  caminho: string
  // sem acao, todo perfil logado ve
  acao?: Acao
}

const ITENS: ItemNavegacao[] = [
  { id: 'inicio', rotulo: 'Início', icone: 'inicio', caminho: '/' },
  { id: 'lotes', rotulo: 'Lotes', icone: 'lotes', caminho: '/lotes' },
  { id: 'estoque', rotulo: 'Estoque', icone: 'estoque', caminho: '/estoque', acao: 'movimentarEstoque' },
  { id: 'alertas', rotulo: 'Alertas', icone: 'alertas', caminho: '/alertas' },
]

export function itensDoPerfil(perfil: Perfil): ItemNavegacao[] {
  return ITENS.filter((i) => !i.acao || permite(perfil, i.acao))
}

// qual item acende na navbar pra cada rota. telas sem item proprio acendem o Inicio, que e de onde elas saem
// tela da conta: Configuracoes. o destaque da navbar circula o avatar
const TELAS_DA_CONTA = ['/configuracao']

export function idAtivo(caminho: string): IdNav | 'conta' {
  if (TELAS_DA_CONTA.some((t) => caminho === t || caminho.startsWith(`${t}/`))) return 'conta'
  const achado = ITENS.find((i) => i.caminho !== '/' && (caminho === i.caminho || caminho.startsWith(`${i.caminho}/`)))
  return achado?.id ?? 'inicio'
}

type Atalho = { rotulo: string; descricao: string; icone: NomeIcone; caminho: string; acao: Acao }

// o que a pessoa faz no dia a dia. os dois primeiros viram os cartoes grandes do Inicio no celular
export const REGISTROS: Atalho[] = [
  { rotulo: 'Registrar mortalidade', descricao: 'Aves perdidas no lote', icone: 'baixa', caminho: '/lotes?mortalidade=1', acao: 'registrarMortalidade' },
  { rotulo: 'Registrar alimentação', descricao: 'Ração usada no lote', icone: 'racao', caminho: '/lotes?alimentacao=1', acao: 'registrarAlimentacao' },
  { rotulo: 'Movimentar estoque', descricao: 'Entrada ou saída de insumo', icone: 'caminhao', caminho: '/estoque?entrada=1', acao: 'movimentarEstoque' },
  { rotulo: 'Novo lote', descricao: 'Alojar um novo grupo de aves', icone: 'lotes', caminho: '/lotes?novo=1', acao: 'cadastrarLote' },
]

export function registrosDoPerfil(perfil: Perfil): Atalho[] {
  return REGISTROS.filter((r) => permite(perfil, r.acao))
}
