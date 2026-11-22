package br.ufpb.aps.granja.policy;

public abstract class CriadorPoliticaAlerta {

    protected abstract PoliticaAlertaMortalidade criarPolitica(double limiteAtencao, double limiteCritico);

    public final PoliticaAlertaMortalidade configurar(double limiteAtencao, double limiteCritico) {
        return criarPolitica(limiteAtencao, limiteCritico);
    }
}
