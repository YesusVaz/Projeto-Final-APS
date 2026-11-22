import { createContext, useContext } from 'react'
import type { Perfil } from '../api/http'
import type { Sessao } from '../api/sessao'

export type ContextoSessao = {
  sessao: Sessao | null
  perfil: Perfil | null
  aviso: string | null
  entrar: (sessao: Sessao) => void
  sair: () => Promise<void>
  aoErro: (erro: unknown) => boolean
}

export const SessaoContexto = createContext<ContextoSessao | null>(null)

export function useSessao(): ContextoSessao {
  const contexto = useContext(SessaoContexto)
  if (!contexto) throw new Error('useSessao precisa estar dentro do SessaoProvider.')
  return contexto
}

export function useLogado(): { token: string; perfil: Perfil; nome: string; login: string } {
  const { sessao } = useSessao()
  if (!sessao) throw new Error('Tela protegida aberta sem sessão.')
  return sessao
}
