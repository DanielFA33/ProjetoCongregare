/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package congregare.membro.controlador;

import com.br.congregare.multitenati.TenantContext;
import com.br.congregare.multitenati.TenantService;
import com.br.congregare.security.TokenRecuperacao;
import congregare.congregare.utilitarios.Mensagem;
import congregare.congregare.utilitarios.TokenRecuperacaoServico;
import congregare.congregare.utilitarios.UsuarioServico;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import pricipal.pessoa.pessoa.Usuario;

/**
 *
 * @author atdan
 */
@Named
@ViewScoped
public class NovaSenhaManager implements Serializable {

    private String senha;
    private String confirmacao;

    @EJB
    private TokenRecuperacaoServico tokenServico;

    @EJB
    private UsuarioServico usuarioServico;

    @EJB
    private TenantService tenantService;
    
    private String token;
    
@PostConstruct
    public void init() {
        token = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getRequestParameterMap()
                .get("token");
        if (token == null || token.isBlank()) {
            Mensagem.erro("Link inválido.");
        }
    }

    // ----------------------
    // Método para salvar nova senha
    // ----------------------
    public void salvar() {
        if (token == null || token.isBlank()) {
            Mensagem.erro("Token inválido ou expirado.");
            return;
        }

        TokenRecuperacao tr = tokenServico.buscarValido(token);

        if (tr == null) {
            Mensagem.erro("Token inválido ou expirado.");
            return;
        }

        if (senha == null || confirmacao == null || !senha.equals(confirmacao)) {
            Mensagem.erro("As senhas não coincidem.");
            return;
        }

        Usuario usuario = tr.getUsuario();

        // ----------------------
        // Ativa o tenant do usuário
        // ----------------------
        TenantContext.setTenant(usuario.getCliente().getSchemaNome());

        try {
            // Salva a senha como string normal
            usuario.setSenha(senha);

            // Marca token como usado
            tr.setUsado(true);

            // Atualiza usuário e token
            usuarioServico.atualizar(usuario);
            tokenServico.atualizar(tr);

            Mensagem.msg("Senha alterada com sucesso!");
        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.erro("Erro ao alterar a senha.");
        } finally {
            // Limpa tenant após operação
            TenantContext.clear();
        }
    }
    // getters/setters

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getConfirmacao() {
        return confirmacao;
    }

    public void setConfirmacao(String confirmacao) {
        this.confirmacao = confirmacao;
    }

    public TokenRecuperacaoServico getTokenServico() {
        return tokenServico;
    }

    public void setTokenServico(TokenRecuperacaoServico tokenServico) {
        this.tokenServico = tokenServico;
    }

    public UsuarioServico getUsuarioServico() {
        return usuarioServico;
    }

    public void setUsuarioServico(UsuarioServico usuarioServico) {
        this.usuarioServico = usuarioServico;
    }

    public TenantService getTenantService() {
        return tenantService;
    }

    public void setTenantService(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
    
    
}

    

