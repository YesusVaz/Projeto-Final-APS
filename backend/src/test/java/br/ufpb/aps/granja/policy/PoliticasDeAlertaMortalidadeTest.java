package br.ufpb.aps.granja.policy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** RN24: duas politicas trocaveis (Strategy) pra classificar a mortalidade por limite. */
class PoliticasDeAlertaMortalidadeTest {

    @Test
    void diariaClassificaExatamenteNosLimites() {
        PoliticaAlertaMortalidade politica = new AlertaMortalidadeDiaria(1.0, 2.0);

        assertEquals(NivelAlerta.NORMAL, politica.avaliar(new ResumoMortalidade(1000, 9, 9)));
        assertEquals(NivelAlerta.ATENCAO, politica.avaliar(new ResumoMortalidade(1000, 10, 10)), "1,0% == limite de atenção");
        assertEquals(NivelAlerta.ATENCAO, politica.avaliar(new ResumoMortalidade(1000, 19, 19)));
        assertEquals(NivelAlerta.CRITICO, politica.avaliar(new ResumoMortalidade(1000, 20, 20)), "2,0% == limite crítico");
    }

}
