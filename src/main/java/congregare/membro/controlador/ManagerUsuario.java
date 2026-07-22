/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package congregare.membro.controlador;

import com.br.congregare.cliente.ClienteIgreja;
import com.br.congregare.login.UsuarioLoginIndex;
import com.br.congregare.login.UsuarioLoginIndexServico;
import com.br.congregare.multitenati.TenantContext;
import congregare.congregare.utilitarios.Mensagem;
import congregare.congregare.utilitarios.PermissaoServico;
import congregare.congregare.utilitarios.UsuarioServico;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import pricipal.pessoa.pessoa.Permissao;
import pricipal.pessoa.pessoa.Usuario;

/**
 *
 * @author atdan
 */
@Named
@ViewScoped
public class ManagerUsuario implements Serializable {

    @EJB
    private UsuarioServico usuarioservico;
    @EJB
    private PermissaoServico permissaoServico;
    
        @EJB
private UsuarioLoginIndexServico usuarioLoginIndexServico;


    private Usuario usuario;
    
    private ClienteIgreja cliente;

    private List<Usuario> usuarios;

    private List<Usuario> usuariosFiltrados;
    private Usuario usuarioAutenticado;
    private List<Permissao> permissoesDisponiveis;     // Para preencher o select
//    private List<Permissao> permissoesSelecionadas;
    private Set<Permissao> permissoesSelecionadas;
    private boolean modoEdicao = false; // controla se estamos editando



@PostConstruct
public void instanciar() {
    usuario = new Usuario();
    permissoesSelecionadas = new HashSet<>();

    // 🔥 RECUPERA CLIENTE DA SESSÃO
    cliente = (ClienteIgreja) FacesContext.getCurrentInstance()
            .getExternalContext()
            .getSessionMap()
            .get("clienteLogado");

    if (cliente == null) {
        throw new RuntimeException("Cliente não encontrado na sessão.");
    }

    carregarDados();
}



public void carregarDados() {
    permissoesDisponiveis = permissaoServico.listarTodas();
    usuariosFiltrados = usuarioservico.buscarUsuariosPorCliente(cliente);
}



    public void salvarusuario() {
        usuario.setPermissoes(new HashSet<>(permissoesSelecionadas));
        usuarioservico.salvarUsuario(usuario);
        usuario = new Usuario();
        permissoesSelecionadas.clear();
        carregarDados();
        Mensagem.msg("Usuário salvo com sucesso!");
    }
    
    

public void salvarusuario1() {
    try {
        String tenantAtual = TenantContext.getTenant();

        if (tenantAtual == null || tenantAtual.isBlank()) {
            throw new IllegalStateException("Tenant não definido para salvar usuário.");
        }

        if (usuarioLoginIndexServico.existeNomeUsuarioGlobal(usuario.getNomeusuario())) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Erro", "Nome de usuário já existe no sistema."));
            return;
        }

        usuario.setCliente(cliente);
        usuario.setAtivo(true);
        usuario.setPermissoes(new HashSet<>(permissoesSelecionadas));

        usuarioservico.salvarUsuario(usuario);

        UsuarioLoginIndex index = new UsuarioLoginIndex();
        index.setNomeUsuario(usuario.getNomeusuario());
        index.setTenantNome(tenantAtual);
        index.setClienteId(cliente != null ? cliente.getId() : null);
        index.setAtivo(true);

        usuarioLoginIndexServico.salvar(index);

        Mensagem.msg("Usuário cadastrado com sucesso!");

        usuario = new Usuario();
        permissoesSelecionadas.clear();

        carregarDados();

    } catch (Exception e) {
        e.printStackTrace();
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Erro", "Erro ao salvar usuário."));
    }
}

   

    public String listarPermissoes(Usuario usuario) {
        if (usuario == null || usuario.getPermissoes() == null || usuario.getPermissoes().isEmpty()) {
            return "";
        }
        return usuario.getPermissoes().stream()
                .map(Permissao::getNome)
                .collect(Collectors.joining(", "));
    }

    public void carregarUsuario(Usuario u) {
        this.usuario = u;
        this.permissoesSelecionadas = new HashSet<>(u.getPermissoes());
        usuario.setPermissoes(new HashSet<>(permissoesSelecionadas)); // aqui ainda converte para Set ao salvar
        this.modoEdicao = true;
    }

    public void atualizarUsuario() {
    usuario.setCliente(cliente); // 🔥 garante
    usuario.setPermissoes(permissoesSelecionadas);

    usuarioservico.atualizarUsuario(usuario);

    usuario = new Usuario();
    permissoesSelecionadas = new HashSet<>();
    modoEdicao = false;

    carregarDados();
    Mensagem.msg("Usuário atualizado com sucesso!");
}

    

    public void excluirUsuario(Usuario u) {
    try {
        usuarioservico.excluirUsuario(u.getId()); // 🔥 PASSA O ID
        usuariosFiltrados = usuarioservico.buscarUsuariosPorCliente(cliente);

        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO,
                        "Sucesso", "Usuário excluído com sucesso!"));

    } catch (Exception e) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        "Erro", "Erro ao excluir usuário: " + e.getMessage()));
    }
}


    public UsuarioServico getUsuarioservico() {
        return usuarioservico;
    }

    public void setUsuarioservico(UsuarioServico usuarioservico) {
        this.usuarioservico = usuarioservico;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public List<Usuario> getUsuarios() {
        return usuarios;
    }

    public void setUsuarios(List<Usuario> usuarios) {
        this.usuarios = usuarios;
    }

    public PermissaoServico getPermissaoServico() {
        return permissaoServico;
    }

    public void setPermissaoServico(PermissaoServico permissaoServico) {
        this.permissaoServico = permissaoServico;
    }

    public List<Permissao> getPermissoesDisponiveis() {
        return permissoesDisponiveis;
    }

    public void setPermissoesDisponiveis(List<Permissao> permissoesDisponiveis) {
        this.permissoesDisponiveis = permissoesDisponiveis;
    }

    public List<Usuario> getUsuariosFiltrados() {
        return usuariosFiltrados;
    }

    public void setUsuariosFiltrados(List<Usuario> usuariosFiltrados) {
        this.usuariosFiltrados = usuariosFiltrados;
    }

    public boolean isModoEdicao() {
        return modoEdicao;
    }

    public void setModoEdicao(boolean modoEdicao) {
        this.modoEdicao = modoEdicao;
    }

    public Set<Permissao> getPermissoesSelecionadas() {
        return permissoesSelecionadas;
    }

    public void setPermissoesSelecionadas(Set<Permissao> permissoesSelecionadas) {
        this.permissoesSelecionadas = permissoesSelecionadas;
    }

    public Usuario getUsuarioAutenticado() {
        return usuarioAutenticado;
    }

    public void setUsuarioAutenticado(Usuario usuarioAutenticado) {
        this.usuarioAutenticado = usuarioAutenticado;
    }

    public ClienteIgreja getCliente() {
        return cliente;
    }

    public void setCliente(ClienteIgreja cliente) {
        this.cliente = cliente;
    }

}
