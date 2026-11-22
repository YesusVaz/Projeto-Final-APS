package br.ufpb.aps.granja.policy;

public class CriadorAlertaDiario extends CriadorPoliticaAlerta {

    @Override
    protected PoliticaAlertaMortalidade criarPolitica(double limiteAtencao, double limiteCritico) {
        return new AlertaMortalidadeDiaria(limiteAtencao, limiteCritico);
    }
}
