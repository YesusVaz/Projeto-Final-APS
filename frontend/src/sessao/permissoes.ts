import type { Perfil } from '../api/http'

export type Acao =
  | 'cadastrarLote'
  | 'encerrarLote'
  | 'registrarBaixa'
  | 'registrarEntradaAnimais'
  | 'registrarMortalidade'
  | 'registrarAlimentacao'
  | 'movimentarEstoque'
  | 'cadastrarInsumo'
  | 'consultarAlertasEstoque'
  | 'configurarLimites'

const PERMITIDAS: Record<Exclude<Perfil, 'gestor'>, Acao[]> = {
  tecnico: ['cadastrarLote', 'encerrarLote', 'registrarBaixa', 'registrarEntradaAnimais'],
  funcionario: ['registrarMortalidade', 'movimentarEstoque', 'registrarAlimentacao'],
}

export function permite(perfil: Perfil, acao: Acao): boolean {
  return perfil === 'gestor' || PERMITIDAS[perfil].includes(acao)
}

export const ROTULO_PERFIL: Record<Perfil, string> = {
  gestor: 'Gestor',
  tecnico: 'Técnico',
  funcionario: 'Funcionário',
}
