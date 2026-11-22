export function CabecalhoAcesso({ titulo, descricao }: { titulo: string; descricao: string }) {
  return (
    <>
      <h1 data-titulo-pagina tabIndex={-1} className="text-[40px] leading-[1.08] font-medium tracking-[-0.035em] outline-none">
        {titulo}
      </h1>
      <p className="mt-2.5 text-base text-ink-3">{descricao}</p>
    </>
  )
}
