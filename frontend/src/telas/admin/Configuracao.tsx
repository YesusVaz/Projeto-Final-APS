import { useState, type FormEvent } from 'react'
import { consultarConfiguracaoAlerta, salvarConfiguracaoAlerta, type ConfiguracaoAlerta } from '../../api/admin'
import { ROTULO_CRITERIO, type CriterioAlerta } from '../../api/tiposExtras'
import { useCarregar } from '../../hooks/useCarregar'
import { permite, ROTULO_PERFIL } from '../../sessao/permissoes'
import { useLogado, useSessao } from '../../sessao/sessaoContexto'
import { Aviso, Botao, CabecalhoPagina, Campo, Cartao, Entrada, EsqueletoLista, Fichas, Pagina, Selo, TituloSecao, useToast } from '../../ui'
import { Carregavel } from '../comum/Carregavel'
import { useEnvio } from '../lotes/useEnvio'

function iniciais(nome: string) {
  const partes = nome.trim().split(/\s+/)
  return ((partes[0]?.[0] ?? '') + (partes.length > 1 ? (partes.at(-1)?.[0] ?? '') : '')).toUpperCase()
}

// configuracoes da pessoa logada. so o gestor ve tambem os parametros do sistema
export function Configuracao() {
  const { nome, login, perfil } = useLogado()
  const { sair } = useSessao()
  const veParametros = permite(perfil, 'configurarLimites')
  return (
    <Pagina>
      <CabecalhoPagina titulo="Configurações" descricao="Sua conta e, para o gestor, os limites do alerta de mortalidade." />

      <Cartao className="flex max-w-[1040px] flex-wrap items-center gap-5">
        <span className="flex size-16 shrink-0 items-center justify-center rounded-full bg-barra-fundo text-xl font-medium text-ink-hover">{iniciais(nome)}</span>
        <div className="min-w-0 flex-1">
          <p className="truncate text-xl font-medium tracking-[-0.02em]">{nome}</p>
          <p className="mt-0.5 truncate font-mono text-[13.5px] text-ink-3">{login}</p>
          <div className="mt-2">
            <Selo nivel="info">{ROTULO_PERFIL[perfil]}</Selo>
          </div>
        </div>
        <Botao variante="contorno" icone="sair" onClick={() => void sair()} className="min-h-11">
          Sair da conta
        </Botao>
      </Cartao>

      {veParametros ? <Limites /> : null}
    </Pagina>
  )
}

function Limites() {
  const alerta = useCarregar(consultarConfiguracaoAlerta)
  return (
    <section className="mt-12">
      <TituloSecao>Limites de alerta</TituloSecao>
      <div className="mt-4 max-w-[520px]">
        <Carregavel carga={alerta.carga} recarregar={alerta.recarregar} esqueleto={<EsqueletoLista linhas={3} />}>
          {(dados) => <FormAlerta inicial={dados} />}
        </Carregavel>
      </div>
    </section>
  )
}

function FormAlerta({ inicial }: { inicial: ConfiguracaoAlerta }) {
  const { token } = useLogado()
  const avisar = useToast()
  const { enviando, erro, enviar } = useEnvio()
  const [criterio, setCriterio] = useState<CriterioAlerta>(inicial.criterio)
  const [atencao, setAtencao] = useState(String(inicial.atencao))
  const [critico, setCritico] = useState(String(inicial.critico))
  const [erros, setErros] = useState<Partial<Record<'atencao' | 'critico', string>>>({})

  async function submeter(e: FormEvent) {
    e.preventDefault()
    const a = Number(atencao.replace(',', '.'))
    const c = Number(critico.replace(',', '.'))
    const novos: typeof erros = {}
    if (atencao.trim() === '' || !Number.isFinite(a) || a <= 0 || a > 100) novos.atencao = 'Informe uma porcentagem entre 0 e 100.'
    if (critico.trim() === '' || !Number.isFinite(c) || c <= 0 || c > 100) novos.critico = 'Informe uma porcentagem entre 0 e 100.'
    else if (!novos.atencao && c <= a) novos.critico = 'O limite crítico precisa ser maior que o de atenção.'
    setErros(novos)
    if (Object.keys(novos).length > 0) return
    await enviar(async () => {
      await salvarConfiguracaoAlerta(token, { criterio, atencao: a, critico: c })
      avisar({ texto: 'Limites de mortalidade salvos.' })
    })
  }

  return (
    <Cartao>
      <h2 className="text-lg font-medium tracking-[-0.015em]">Alerta de mortalidade</h2>
      <p className="mt-1 mb-5 text-sm text-ink-3">Quando a mortalidade passa desses limites, o lote entra nos alertas.</p>
      <form onSubmit={(e) => void submeter(e)} noValidate className="flex flex-col gap-4">
        {erro ? <Aviso tom="critico">{erro}</Aviso> : null}
        <div className="flex flex-col gap-1.5">
          <span className="text-[13px] font-medium text-ink-hover">Como medir</span>
          <Fichas
            rotulo="Como medir"
            valor={criterio}
            onMudar={setCriterio}
            opcoes={(Object.keys(ROTULO_CRITERIO) as CriterioAlerta[]).map((c) => ({ id: c, rotulo: ROTULO_CRITERIO[c] }))}
          />
        </div>
        <div className="grid gap-4 sm:grid-cols-2">
          <Campo rotulo="Atenção (%)" erro={erros.atencao}>
            {(c) => <Entrada {...c} mono inputMode="decimal" value={atencao} onChange={(e) => setAtencao(e.target.value)} />}
          </Campo>
          <Campo rotulo="Crítico (%)" erro={erros.critico}>
            {(c) => <Entrada {...c} mono inputMode="decimal" value={critico} onChange={(e) => setCritico(e.target.value)} />}
          </Campo>
        </div>
        <Botao type="submit" disabled={enviando} className="min-h-11 self-start">
          {enviando ? 'Salvando...' : 'Salvar limites'}
        </Botao>
      </form>
    </Cartao>
  )
}
