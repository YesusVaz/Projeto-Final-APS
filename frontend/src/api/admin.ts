import { chamar } from './http'
import type { CriterioAlerta } from './tiposExtras'

export type ConfiguracaoAlerta = {
  criterio: CriterioAlerta
  atencao: number
  critico: number
}

export const consultarConfiguracaoAlerta = (token: string) =>
  chamar<ConfiguracaoAlerta>('/configuracao/alerta', { token })

export const salvarConfiguracaoAlerta = (token: string, dados: ConfiguracaoAlerta) =>
  chamar<ConfiguracaoAlerta>('/configuracao/alerta', { metodo: 'PUT', token, corpo: dados })
