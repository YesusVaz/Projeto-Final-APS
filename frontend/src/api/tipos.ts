
export type Especie = 'FRANGO_CORTE' | 'POEDEIRA'
export type StatusLote = 'ATIVO' | 'ENCERRADO'
export type NivelAlerta = 'NORMAL' | 'ATENCAO' | 'CRITICO'
export type CategoriaInsumo = 'RACAO' | 'VACINA' | 'MEDICAMENTO' | 'MATERIAL'

export type MotivoSaida = 'VENDA' | 'DESCARTE' | 'TRANSFERENCIA'

export type TipoMovimentoLote =
  | 'ENTRADA_INICIAL'
  | 'ENTRADA_ADICIONAL'
  | 'MORTALIDADE'
  | 'BAIXA_VENDA'
  | 'BAIXA_DESCARTE'
  | 'BAIXA_TRANSFERENCIA'

export const ROTULO_ESPECIE: Record<Especie, string> = {
  FRANGO_CORTE: 'Frango de corte',
  POEDEIRA: 'Poedeira',
}

export const ROTULO_STATUS_LOTE: Record<StatusLote, string> = {
  ATIVO: 'Ativo',
  ENCERRADO: 'Encerrado',
}

export const ROTULO_MOTIVO: Record<MotivoSaida, string> = {
  VENDA: 'Venda',
  DESCARTE: 'Descarte',
  TRANSFERENCIA: 'Transferência',
}

export const ROTULO_TIPO_MOVIMENTO: Record<TipoMovimentoLote, string> = {
  ENTRADA_INICIAL: 'Entrada inicial',
  ENTRADA_ADICIONAL: 'Entrada de aves',
  MORTALIDADE: 'Mortalidade',
  BAIXA_VENDA: 'Baixa por venda',
  BAIXA_DESCARTE: 'Baixa por descarte',
  BAIXA_TRANSFERENCIA: 'Baixa por transferência',
}

export const ROTULO_NIVEL: Record<NivelAlerta, string> = {
  NORMAL: 'Normal',
  ATENCAO: 'Atenção',
  CRITICO: 'Crítico',
}

export function novoCodigoLancamento(): string {
  return `LAN-${crypto.randomUUID()}`
}
