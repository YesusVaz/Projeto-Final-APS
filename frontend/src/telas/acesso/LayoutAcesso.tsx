import { motion } from 'motion/react'
import { useOutlet } from 'react-router'
import { Marca } from '../../ui'
import { PainelLateral } from './PainelLateral'

// moldura da tela publica. no escopo minimo so existe o login (o cadastro de usuarios nao faz parte)
export function LayoutAcesso() {
  const outlet = useOutlet()

  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      transition={{ duration: 0.3 }}
      className="mx-auto flex min-h-dvh w-full max-w-[1160px] items-center justify-center gap-14 px-5 py-8"
    >
      <PainelLateral cadastro={false} />

      <section className="flex w-full max-w-[460px] min-w-0 flex-col md:min-h-[700px] md:flex-1">
        <Marca className="mb-8 self-center md:hidden" />
        <div className="-mx-3 mt-8 flex flex-1 flex-col justify-center overflow-x-clip px-3 py-2">{outlet}</div>
      </section>
    </motion.div>
  )
}
