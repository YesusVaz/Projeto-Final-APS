package br.ufpb.aps.granja.policy;

public class CriadorAlertaAcumulado extends CriadorPoliticaAlerta {

    @Override
    protected PoliticaAlertaMortalidade criarPolitica(double limiteAtencao, double limiteCritico) {
        return new AlertaMortalidadeAcumulada(limiteAtencao, limiteCritico);
    }
}
