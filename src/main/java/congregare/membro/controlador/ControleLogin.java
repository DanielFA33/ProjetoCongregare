package congregare.membro.controlador;

import com.br.congregare.cliente.ClienteIgreja;
import com.br.congregare.login.UsuarioLoginIndex;
import com.br.congregare.login.UsuarioLoginIndexServico;
import com.br.congregare.multitenati.TenantContext;
import congregare.congregare.utilitarios.UsuarioServico;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import pricipal.pessoa.pessoa.Usuario;

@Named(value = "controleLogin")
@SessionScoped
public class ControleLogin implements Serializable {

    private Usuario usuarioLogado;

    private ClienteIgreja clienteLogado;

    @EJB
    private UsuarioServico usuarioServico;

    @EJB
    private ClienteIgrejaServico clienteservico;

    @EJB
    private UsuarioLoginIndexServico usuarioLoginIndexServico;

    private String usuario;
    private String senha;

    @PostConstruct
    public void init() {
        Object clienteSessao = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getSessionMap()
                .get("clienteLogado");

        if (clienteSessao instanceof ClienteIgreja) {
            this.clienteLogado = (ClienteIgreja) clienteSessao;
        }
    }

    // ========== LOGIN MULTI-TENANT ==========
    public String efetuarLogin() {
        try {
            FacesContext fc = FacesContext.getCurrentInstance();
            HttpSession session = (HttpSession) fc.getExternalContext().getSession(true);

            // limpa contexto anterior
            TenantContext.clear();

            session.removeAttribute("tenant");
            session.removeAttribute("usuarioLogado");
            session.removeAttribute("clienteLogado");

            // 1. busca o usuário no índice global
            UsuarioLoginIndex index = usuarioLoginIndexServico.buscarPorNomeUsuario(usuario);

            if (index == null) {
                mostrarErro("Erro", "Usuário ou senha inválidos.");
                return null;
            }

            String tenant = index.getTenantNome();

            if (tenant == null || tenant.isBlank() || "public".equalsIgnoreCase(tenant)) {
                mostrarErro("Erro", "Tenant inválido para o usuário.");
                return null;
            }

            // 2. ativa tenant na sessão e no contexto
            session.setAttribute("tenant", tenant);
            TenantContext.setTenant(tenant);

            usuarioServico.limparCache();
            clienteservico.limparCache();

            // 3. autentica dentro do tenant
            Usuario autenticado = usuarioServico.autenticar(usuario, senha);

            if (autenticado == null) {
                session.removeAttribute("tenant");
                TenantContext.clear();
                mostrarErro("Erro", "Usuário ou senha inválidos.");
                return null;
            }

            // 4. busca o cliente do tenant
            ClienteIgreja cliente = clienteservico.buscarPorSchemaNome(tenant);

            if (cliente == null) {
                session.removeAttribute("tenant");
                session.removeAttribute("usuarioLogado");
                session.removeAttribute("clienteLogado");
                TenantContext.clear();
                mostrarErro("Erro", "Cliente não encontrado para o tenant autenticado.");
                return null;
            }

   
            this.usuarioLogado = autenticado;
            this.clienteLogado = cliente;

            session.setAttribute("usuarioLogado", autenticado);
            session.setAttribute("clienteLogado", cliente);
            session.setAttribute("tenant", cliente.getSchemaNome());

// reforça TenantContext com o schema do cliente
            TenantContext.setTenant(cliente.getSchemaNome());

// debug temporário
            System.out.println("=== LOGIN OK ===");
            System.out.println("Session ID: " + session.getId());
            System.out.println("tenant: " + session.getAttribute("tenant"));
            System.out.println("clienteLogado: " + session.getAttribute("clienteLogado"));
            System.out.println("usuarioLogado: " + session.getAttribute("usuarioLogado"));
            System.out.println("statusAssinatura: " + cliente.getStatusAssinatura());

           this.usuario = "";
            this.senha = "";

            return "/index?faces-redirect=true";

        } catch (Exception e) {
            e.printStackTrace();

            TenantContext.clear();

            FacesContext fc = FacesContext.getCurrentInstance();
            HttpSession session = (HttpSession) fc.getExternalContext().getSession(false);

            if (session != null) {
                session.removeAttribute("tenant");
                session.removeAttribute("usuarioLogado");
                session.removeAttribute("clienteLogado");
            }

            mostrarErro("Erro", "Falha técnica ao processar login.");
            return null;
        }
    }

    public void atualizarClienteLogadoSessao(ClienteIgreja clienteAtualizado) {
        this.clienteLogado = clienteAtualizado;
        FacesContext.getCurrentInstance()
                .getExternalContext()
                .getSessionMap()
                .put("clienteLogado", clienteAtualizado);
    }

    public ClienteIgreja getClienteLogado() {
        return clienteLogado;
    }

    public void setClienteLogado(ClienteIgreja clienteLogado) {
        this.clienteLogado = clienteLogado;
    }

    public boolean isAssinaturaAtiva() {
        if (clienteLogado == null) {
            Object clienteSessao = FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getSessionMap()
                    .get("clienteLogado");

            if (clienteSessao instanceof ClienteIgreja) {
                clienteLogado = (ClienteIgreja) clienteSessao;
            }
        }

        return clienteLogado != null
                && clienteLogado.getStatusAssinatura() != null
                && "ATIVA".equalsIgnoreCase(clienteLogado.getStatusAssinatura());
    }


    public boolean isAssinaturaBloqueada() {
        return !isAssinaturaAtiva();
    }

    public boolean isAdmin() {
        return usuarioLogado != null && usuarioLogado.temPermissao("ADMINISTRADOR");
    }

    public String getNomeIgreja() {
        if (clienteLogado == null) {
            Object clienteSessao = FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getSessionMap()
                    .get("clienteLogado");

            if (clienteSessao instanceof ClienteIgreja) {
                clienteLogado = (ClienteIgreja) clienteSessao;
            }
        }

        if (clienteLogado == null) {
            return "";
        }

        return clienteLogado.getNomeIgreja();
    }


    private void mostrarErro(String titulo, String detalhe) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, titulo, detalhe));
    }

    public String logout() {
        FacesContext fc = FacesContext.getCurrentInstance();
        HttpSession session = (HttpSession) fc.getExternalContext().getSession(false);

        if (session != null) {
            session.invalidate();
        }

        TenantContext.clear();
        return "/paginas/login?faces-redirect=true";
    }

    // Getters/Setters
    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public void setUsuarioLogado(Usuario usuarioLogado) {
        this.usuarioLogado = usuarioLogado;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
}
