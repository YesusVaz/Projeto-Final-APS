package br.ufpb.aps.granja;

import br.ufpb.aps.granja.api.ApiGranja;
import br.ufpb.aps.granja.persistencia.Banco;

import java.io.IOException;

public final class Main {

    public static void main(String[] args) throws IOException {
        boolean demo = "1".equals(System.getenv("GRANJA_DEMO"));
        String arquivo = System.getenv("GRANJA_DB");
        if (arquivo != null && arquivo.isBlank()) {
            arquivo = null;
        }
        for (String arg : args) {
            if ("--demo".equals(arg)) {
                demo = true;
            } else {
                arquivo = arg;
            }
        }
        Banco banco = arquivo != null ? Banco.arquivo(arquivo) : Banco.memoria();
        Composicao.Aplicacao app = Composicao.criar(banco);
        UsuariosDeDemonstracao.semear(app);
        if (demo) {
            try {
                System.out.println(DadosDeDemonstracao.semear(app)
                        ? "Dados de exemplo criados (lotes, estoque, alimentação e mortalidade)."
                        : "Dados de exemplo não criados: o banco já tem lotes.");
            } catch (RuntimeException e) {
                System.out.println("Dados de exemplo não foram criados: " + e.getMessage());
            }
        }

        int porta = Integer.parseInt(System.getenv().getOrDefault("PORTA", "8080"));
        String host = System.getenv().getOrDefault("HOST", "127.0.0.1");
        new ApiGranja(app)
                .iniciar(host, porta);

        System.out.println(arquivo != null
                ? "Banco em arquivo: " + arquivo
                : "Banco em memória: os dados somem ao encerrar.");
        System.out.println("API em http://" + host + ":" + porta + "/api");
    }
}
