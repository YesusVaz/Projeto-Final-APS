import { chamar, perfilDaApi, type Perfil } from './http'

export type Sessao = {
  token: string
  login: string
  nome: string
  perfil: Perfil
}

type SessaoApi = Omit<Sessao, 'perfil'> & { perfil: string }

export async function entrar(login: string, senha: string): Promise<Sessao> {
  const dados = await chamar<SessaoApi>('/login', { metodo: 'POST', corpo: { login, senha } })
  return { ...dados, perfil: perfilDaApi(dados.perfil) }
}

export async function sair(token: string): Promise<void> {
  await chamar('/logout', { metodo: 'POST', token }).catch(() => undefined)
}
