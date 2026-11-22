package br.ufpb.aps.granja.repository;

import br.ufpb.aps.granja.model.Perfil;
import br.ufpb.aps.granja.model.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository {

    Usuario inserir(String login, String email, String nome, String senhaHash, Perfil perfil, boolean ativo);

    Optional<Usuario> buscarPorLogin(String login);

    Optional<Usuario> buscarPorId(long id);

    List<Usuario> listar();

    Optional<Usuario> buscarPorEmail(String email);

    void atualizar(Usuario usuario);

    long contar();
}
