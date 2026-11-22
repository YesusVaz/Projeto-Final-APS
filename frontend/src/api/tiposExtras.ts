// tipos e rotulos das telas de estoque e alerta. mesma regra do tipos.ts: enum chega em MAIUSCULO e fica assim

export type TipoMovimentoEstoque = 'ENTRADA' | 'SAIDA'
export type OrigemMovimento = 'COMPRA' | 'ALIMENTACAO' | 'VACINACAO' | 'TRATAMENTO' | 'USO_GERAL'
export type CriterioAlerta = 'DIARIO' | 'ACUMULADO'

export const ROTULO_CATEGORIA_INSUMO = {
  RACAO: 'Ração',
  VACINA: 'Vacina',
  MEDICAMENTO: 'Medicamento',
  MATERIAL: 'Material',
} as const

export const ROTULO_ORIGEM: Record<OrigemMovimento, string> = {
  COMPRA: 'Compra',
  ALIMENTACAO: 'Alimentação',
  VACINACAO: 'Vacinação',
  TRATAMENTO: 'Tratamento',
  USO_GERAL: 'Uso geral',
}

export const ROTULO_CRITERIO: Record<CriterioAlerta, string> = {
  DIARIO: 'Por dia',
  ACUMULADO: 'Acumulado no lote',
}
