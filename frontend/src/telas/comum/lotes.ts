import type { AlertaMortalidade, Lote } from '../../api/lotes'
import type { NivelAlerta } from '../../api/tipos'
import type { NivelSelo, TomProgresso } from '../../ui'

export const NIVEL_SELO: Record<NivelAlerta, NivelSelo> = {
  NORMAL: 'normal',
  ATENCAO: 'atencao',
  CRITICO: 'critico',
}

export function porcentagemSaldo(lote: Pick<Lote, 'saldo' | 'quantidadeInicial'>): number {
  return lote.quantidadeInicial > 0 ? Math.min(100, (lote.saldo / lote.quantidadeInicial) * 100) : 0
}

export const TOM_PROGRESSO: Record<NivelAlerta, TomProgresso> = {
  NORMAL: 'normal',
  ATENCAO: 'atencao',
  CRITICO: 'critico',
}

const PESO: Record<NivelAlerta, number> = { NORMAL: 0, ATENCAO: 1, CRITICO: 2 }

export function nivelPorLote(alertas: AlertaMortalidade[]): Map<number, NivelAlerta> {
  const mapa = new Map<number, NivelAlerta>()
  for (const a of alertas) {
    const atual = mapa.get(a.loteId)
    if (!atual || PESO[a.nivel] > PESO[atual]) mapa.set(a.loteId, a.nivel)
  }
  return mapa
}
