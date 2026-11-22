import type { ReactNode } from 'react'
import type { Carga } from '../../hooks/useCarregar'
import { EstadoErro } from '../../ui'

type CarregavelProps<T> = {
  carga: Carga<T>
  recarregar: () => void
  esqueleto: ReactNode
  children: (dados: T) => ReactNode
}

export function Carregavel<T>({ carga, recarregar, esqueleto, children }: CarregavelProps<T>) {
  if (carga.situacao === 'carregando') return esqueleto
  if (carga.situacao === 'erro') return <EstadoErro mensagem={carga.mensagem} onTentar={recarregar} />
  return children(carga.dados)
}
