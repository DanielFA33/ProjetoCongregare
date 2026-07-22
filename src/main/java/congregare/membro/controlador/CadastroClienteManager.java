/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package congregare.membro.controlador;

/**
 *
 * @author atdan
 */
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

import pricipal.pessoa.pessoa.Usuario;  // ✅ correto
import jakarta.faces.context.Flash;
import com.br.congregare.cliente.ClienteIgreja;
import com.br.congregare.login.UsuarioLoginIndex;
import com.br.congregare.login.UsuarioLoginIndexServico;
import com.br.congregare.multitenati.TenantContext;
import com.br.congregare.multitenati.TenantDatabaseInitializer;
import com.br.congregare.multitenati.TenantService;
import com.br.congregare.pagamento.stripe.CadastroPendenteAssinatura;
import com.br.congregare.pagamento.stripe.CadastroPendenteAssinaturaServico;
import com.br.congregare.pagamento.stripe.StripeAssinaturaService;
import com.br.congregare.pagamento.stripe.StripeCheckoutDados;
//import com.br.congregare.pagamento.stripe.Assinatura;
//import com.br.congregare.pagamento.stripe.AssinaturaService;
//import com.br.congregare.pagamento.stripe.StripeService;
import com.stripe.model.checkout.Session;
import congregare.congregare.utilitarios.Mensagem;
import congregare.congregare.utilitarios.PermissaoServico;
import congregare.congregare.utilitarios.UsuarioServico;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import pricipal.pessoa.pessoa.Permissao;

@Named("cadastroClienteManager")
@ViewScoped
public class CadastroClienteManager implements Serializable {

    @EJB
    private ClienteIgrejaServico clienteServico;

    @EJB
    private UsuarioServico usuarioServico;

    @EJB
    private PermissaoServico permissaoServico;

    @EJB
    private StripeAssinaturaService stripeAssinaturaService;

    @EJB
    private TenantService tenantService;

    @EJB
    private CadastroPendenteAssinaturaServico cadastroPendenteServico;

    private String checkoutRef;

    @EJB
    private UsuarioLoginIndexServico usuarioLoginIndexServico;

    @EJB
    private TenantDatabaseInitializer tenantDatabaseInitializer;

    private ClienteIgreja clienteigreja;

    private Usuario usuarioAdmin = new Usuario();  // primeiro usuário

    private Usuario usuario;
    private List<Usuario> usuarios;

    private String assinatura;

    private String stripeSessionId;
    private String stripeCustomerIdTemp;
    private String stripeSubscriptionIdTemp;

    private String parametroRetornoStripe; // Novo campo para capturar QUALQUER um dos parâmetros (assinatura ou checkout)
    private boolean assinaturaConfirmada = false; // O estado REAL do Bean

    @PostConstruct
    public void instanciar() {
        clienteigreja = new ClienteIgreja();

        usuarioAdmin = new Usuario();
        usuarioAdmin.setAtivo(true);
        usuarioAdmin.getPermissoes().clear();

        Boolean confirmadaNoFlash = (Boolean) FacesContext.getCurrentInstance()
                .getExternalContext().getFlash().get("assinaturaConfirmada");

        if (confirmadaNoFlash != null && confirmadaNoFlash) {
            this.assinaturaConfirmada = true;
        }
    }

    public void iniciarAssinatura() {
        try {
            if (clienteigreja.getNomeIgreja() == null || clienteigreja.getNomeIgreja().isBlank()) {
                Mensagem.erro("O nome da igreja é obrigatório.");
                return;
            }

            if (usuarioAdmin.getNomeusuario() == null || usuarioAdmin.getNomeusuario().isBlank()) {
                Mensagem.erro("O usuário administrador é obrigatório.");
                return;
            }

            if (usuarioAdmin.getSenha() == null || usuarioAdmin.getSenha().isBlank()) {
                Mensagem.erro("A senha do administrador é obrigatória.");
                return;
            }

            if (usuarioAdmin.getEmail() == null || usuarioAdmin.getEmail().isBlank()) {
                Mensagem.erro("O e-mail do administrador é obrigatório.");
                return;
            }

            checkoutRef = java.util.UUID.randomUUID().toString();
            TenantContext.setTenant("public");

            CadastroPendenteAssinatura pendente = new CadastroPendenteAssinatura();
            pendente.setCheckoutRef(checkoutRef);
            pendente.setNomeIgreja(clienteigreja.getNomeIgreja());
            pendente.setCnpj(clienteigreja.getCnpj());
            pendente.setTelefone(clienteigreja.getTelefone());
            pendente.setAdminUsuario(usuarioAdmin.getNomeusuario());
            pendente.setAdminNome(usuarioAdmin.getNome());
            pendente.setAdminEmail(usuarioAdmin.getEmail());
            pendente.setAdminSenha(usuarioAdmin.getSenha());
            pendente.setStatus("PENDENTE");

            cadastroPendenteServico.salvar(pendente);
            cadastroPendenteServico.flush();

            String urlCheckout = stripeAssinaturaService.criarCheckoutAssinatura(
                    checkoutRef,
                    usuarioAdmin.getEmail(),
                    clienteigreja.getNomeIgreja()
            );

            FacesContext.getCurrentInstance().getExternalContext().redirect(urlCheckout);

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.erro("Erro ao iniciar a assinatura.");
        }
    }

    public boolean isAssinaturaConfirmada() {
        return this.assinaturaConfirmada;
    }

    public void processarRetornoStripe() {
        try {
            if (this.assinaturaConfirmada) {
                return;
            }

            if (!"success".equalsIgnoreCase(parametroRetornoStripe)
                    && !"ok".equalsIgnoreCase(parametroRetornoStripe)) {
                return;
            }

            if (checkoutRef == null || checkoutRef.isBlank()) {
                Mensagem.erro("Retorno sem referência de checkout.");
                return;
            }

            CadastroPendenteAssinatura pendente = cadastroPendenteServico.buscarPorCheckoutRef(checkoutRef);

            if (pendente == null) {
                Mensagem.erro("Cadastro pendente não encontrado.");
                return;
            }

            clienteigreja.setNomeIgreja(pendente.getNomeIgreja());
            clienteigreja.setCnpj(pendente.getCnpj());
            clienteigreja.setTelefone(pendente.getTelefone());

            usuarioAdmin.setNomeusuario(pendente.getAdminUsuario());
            usuarioAdmin.setNome(pendente.getAdminNome());
            usuarioAdmin.setEmail(pendente.getAdminEmail());
            usuarioAdmin.setSenha(pendente.getAdminSenha());
            usuarioAdmin.setAtivo(true);

            if ((pendente.getStripeCustomerId() == null || pendente.getStripeCustomerId().isBlank()
                    || pendente.getStripeSubscriptionId() == null || pendente.getStripeSubscriptionId().isBlank())
                    && stripeSessionId != null && !stripeSessionId.isBlank()) {

                StripeCheckoutDados dados = stripeAssinaturaService.buscarDadosCheckout(stripeSessionId);

                if (dados != null) {
                    pendente.setStripeCustomerId(dados.getCustomerId());
                    pendente.setStripeSubscriptionId(dados.getSubscriptionId());

                    if (dados.getCustomerId() != null && !dados.getCustomerId().isBlank()
                            && dados.getSubscriptionId() != null && !dados.getSubscriptionId().isBlank()) {
                        pendente.setStatus("PAGO");
                    }

                    cadastroPendenteServico.atualizar(pendente);
                    cadastroPendenteServico.flush();
                }
            }

            pendente = cadastroPendenteServico.buscarPorCheckoutRef(checkoutRef);

            if (pendente.getStripeCustomerId() != null && !pendente.getStripeCustomerId().isBlank()
                    && pendente.getStripeSubscriptionId() != null && !pendente.getStripeSubscriptionId().isBlank()) {

                this.assinaturaConfirmada = true;
                this.stripeCustomerIdTemp = pendente.getStripeCustomerId();
                this.stripeSubscriptionIdTemp = pendente.getStripeSubscriptionId();

                Mensagem.msg("✅ Assinatura confirmada! Finalize o cadastro.");
                this.parametroRetornoStripe = null;
            }

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.erro("Erro ao processar retorno da assinatura.");
        }
    }

    public void salvar() {
        try {
            if (!assinaturaConfirmada) {
                Mensagem.erro("Realize a assinatura antes de concluir o cadastro.");
                return;
            }

            if (stripeCustomerIdTemp == null || stripeCustomerIdTemp.isBlank()
                    || stripeSubscriptionIdTemp == null || stripeSubscriptionIdTemp.isBlank()) {
                Mensagem.erro("Assinatura não vinculada corretamente.");
                return;
            }

            TenantContext.setTenant("public");
            clienteServico.limparCache();

            clienteigreja.setStatusAssinatura("ATIVA");
            clienteigreja.setNomeUsuarioAdmin(usuarioAdmin.getNomeusuario());
            clienteigreja.setEmailAdmin(usuarioAdmin.getEmail());
            clienteigreja.setStripeCustomerId(stripeCustomerIdTemp);
            clienteigreja.setStripeSubscriptionId(stripeSubscriptionIdTemp);

            clienteServico.salvar(clienteigreja);
            clienteServico.flush();

            String schema = "tenant_" + clienteigreja.getId();
            clienteigreja.setSchemaName(schema);
            clienteServico.atualizar(clienteigreja);
            clienteServico.flush();

            tenantService.criarSchema(schema);
            tenantDatabaseInitializer.criarEstruturaTenant(schema);

            TenantContext.setTenant(schema);
            clienteServico.limparCache();

            Permissao adminPerm = permissaoServico.buscarPorNome("ADMINISTRADOR");

            if (adminPerm == null) {
                adminPerm = new Permissao();
                adminPerm.setNome("ADMINISTRADOR");
                permissaoServico.salvar(adminPerm);

                Permissao userPerm = new Permissao();
                userPerm.setNome("USUARIO");
                permissaoServico.salvar(userPerm);

                permissaoServico.flush();
            } else {
                adminPerm = permissaoServico.atualizarPermissao(adminPerm);
            }

            usuarioAdmin.setCliente(clienteigreja);
            usuarioAdmin.setAtivo(true);
            usuarioAdmin.getPermissoes().clear();
            usuarioAdmin.getPermissoes().add(adminPerm);

            usuarioServico.salvarUsuario(usuarioAdmin);
            usuarioServico.flush();

            TenantContext.setTenant("public");
            clienteServico.limparCache();

            UsuarioLoginIndex index = new UsuarioLoginIndex();
            index.setNomeUsuario(usuarioAdmin.getNomeusuario());
            index.setTenantNome(schema);
            index.setClienteId(clienteigreja.getId());
            index.setAtivo(true);

            usuarioLoginIndexServico.salvar(index);

            TenantContext.setTenant("public");
            clienteServico.limparCache();

            CadastroPendenteAssinatura pendente = cadastroPendenteServico.buscarPorCheckoutRef(checkoutRef);
            if (pendente != null) {
                pendente.setStatus("CONCLUIDO");
                cadastroPendenteServico.atualizar(pendente);
            }

            this.assinaturaConfirmada = false;
            this.checkoutRef = null;
            this.stripeSessionId = null;
            this.stripeCustomerIdTemp = null;
            this.stripeSubscriptionIdTemp = null;
            this.parametroRetornoStripe = null;

            instanciar();

            FacesContext.getCurrentInstance().getExternalContext()
                    .redirect(FacesContext.getCurrentInstance().getExternalContext().getRequestContextPath()
                            + "/paginas/cadastroCliente.xhtml");

            Mensagem.msg("Cadastro realizado com sucesso!");

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.erro("Erro ao cadastrar cliente: " + e.getMessage());
        } finally {
            TenantContext.clear();
            if (clienteServico != null) {
                clienteServico.limparCache();
            }
        }
    }

    public void criarPermissoesPadrao() {
        Permissao admin = new Permissao();
        admin.setNome("ADMINISTRADOR");
        permissaoServico.salvar(admin);

        Permissao user = new Permissao();
        user.setNome("USUARIO");
        permissaoServico.salvar(user);

    }

    public void criarUsuarioAdministrador() {
        usuarioAdmin.setAtivo(true);
        usuarioAdmin.getPermissoes().add(
                permissaoServico.buscarPorNome("ADMINISTRADOR")
        );
        usuarioServico.salvarUsuario(usuarioAdmin);
    }

    public ClienteIgrejaServico getClienteServico() {
        return clienteServico;
    }

    public void setClienteServico(ClienteIgrejaServico clienteServico) {
        this.clienteServico = clienteServico;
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

    public ClienteIgreja getClienteigreja() {
        return clienteigreja;
    }

    public void setClienteigreja(ClienteIgreja clienteigreja) {
        this.clienteigreja = clienteigreja;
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

    public Usuario getUsuarioAdmin() {
        return usuarioAdmin;
    }

    public void setUsuarioAdmin(Usuario usuarioAdmin) {
        this.usuarioAdmin = usuarioAdmin;
    }

    public PermissaoServico getPermissaoServico() {
        return permissaoServico;
    }

    public void setPermissaoServico(PermissaoServico permissaoServico) {
        this.permissaoServico = permissaoServico;
    }

    public TenantDatabaseInitializer getTenantDatabaseInitializer() {
        return tenantDatabaseInitializer;
    }

    public void setTenantDatabaseInitializer(TenantDatabaseInitializer tenantDatabaseInitializer) {
        this.tenantDatabaseInitializer = tenantDatabaseInitializer;
    }

//    public AssinaturaService getAssinaturaService() {
//        return assinaturaService;
//    }
//
//    public void setAssinaturaService(AssinaturaService assinaturaService) {
//        this.assinaturaService = assinaturaService;
//    }
//    public StripeService getStripeService() {
//        return stripeService;
//    }
//
//    public void setStripeService(StripeService stripeService) {
//        this.stripeService = stripeService;
//    }
    public String getAssinatura() {
        return assinatura;
    }

    public void setAssinatura(String assinatura) {
        this.assinatura = assinatura;
    }

    public void setAssinaturaConfirmada(boolean assinaturaConfirmada) {
        this.assinaturaConfirmada = assinaturaConfirmada;
    }

    public String getParametroRetornoStripe() {
        return parametroRetornoStripe;
    }

    public void setParametroRetornoStripe(String parametroRetornoStripe) {
        this.parametroRetornoStripe = parametroRetornoStripe;
    }

    public UsuarioLoginIndexServico getUsuarioLoginIndexServico() {
        return usuarioLoginIndexServico;
    }

    public void setUsuarioLoginIndexServico(UsuarioLoginIndexServico usuarioLoginIndexServico) {
        this.usuarioLoginIndexServico = usuarioLoginIndexServico;
    }

    public String getStripeSessionId() {
        return stripeSessionId;
    }

    public void setStripeSessionId(String stripeSessionId) {
        this.stripeSessionId = stripeSessionId;
    }

    public String getStripeCustomerIdTemp() {
        return stripeCustomerIdTemp;
    }

    public void setStripeCustomerIdTemp(String stripeCustomerIdTemp) {
        this.stripeCustomerIdTemp = stripeCustomerIdTemp;
    }

    public String getStripeSubscriptionIdTemp() {
        return stripeSubscriptionIdTemp;
    }

    public void setStripeSubscriptionIdTemp(String stripeSubscriptionIdTemp) {
        this.stripeSubscriptionIdTemp = stripeSubscriptionIdTemp;
    }

    public StripeAssinaturaService getStripeAssinaturaService() {
        return stripeAssinaturaService;
    }

    public void setStripeAssinaturaService(StripeAssinaturaService stripeAssinaturaService) {
        this.stripeAssinaturaService = stripeAssinaturaService;
    }

    public CadastroPendenteAssinaturaServico getCadastroPendenteServico() {
        return cadastroPendenteServico;
    }

    public void setCadastroPendenteServico(CadastroPendenteAssinaturaServico cadastroPendenteServico) {
        this.cadastroPendenteServico = cadastroPendenteServico;
    }

    public String getCheckoutRef() {
        return checkoutRef;
    }

    public void setCheckoutRef(String checkoutRef) {
        this.checkoutRef = checkoutRef;
    }

}
