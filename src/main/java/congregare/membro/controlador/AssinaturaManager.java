///*
// * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
// * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
// */
package congregare.membro.controlador;
//
///**
// *
// * @author atdan
// */
//
//
import com.br.congregare.cliente.ClienteIgreja;
import com.br.congregare.pagamento.stripe.AssinaturaResumoDTO;
import com.br.congregare.pagamento.stripe.StripeAssinaturaService;
import com.stripe.model.Subscription;
import congregare.congregare.utilitarios.Mensagem;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.IOException;
import java.io.Serializable;


@Named("assinaturaManager")
@ViewScoped
public class AssinaturaManager implements Serializable {

    @EJB
    private ClienteIgrejaServico clienteIgrejaServico;

    @EJB
    private StripeAssinaturaService stripeAssinaturaService;

    @Inject
    private ControleLogin controleLogin;

    private AssinaturaResumoDTO resumo;

    @PostConstruct
    public void init() {
        carregarResumo();
    }



    private ClienteIgreja getClienteLogado() {
        Object obj = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getSessionMap()
                .get("clienteLogado");
        return (ClienteIgreja) obj;
    }

    private void atualizarClienteNaSessao(ClienteIgreja cliente) {
        FacesContext.getCurrentInstance()
                .getExternalContext()
                .getSessionMap()
                .put("clienteLogado", cliente);
    }
    
    

    private ClienteIgreja getClienteLogadoSessao() {
        Object obj = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getSessionMap()
                .get("clienteLogado");

        if (obj instanceof ClienteIgreja) {
            return (ClienteIgreja) obj;
        }
        return null;
    }
    
    
    public String getStatusAssinaturaTexto() {
    try {
        ClienteIgreja cliente = getClienteLogadoSessao();

        if (cliente == null || cliente.getStripeSubscriptionId() == null || cliente.getStripeSubscriptionId().isBlank()) {
            return "Não identificada";
        }

        Subscription subscription = Subscription.retrieve(cliente.getStripeSubscriptionId());

        if ("canceled".equalsIgnoreCase(subscription.getStatus())) {
            return "Encerrada";
        }

        if ("active".equalsIgnoreCase(subscription.getStatus())
                && Boolean.TRUE.equals(subscription.getCancelAtPeriodEnd())) {
            return "Cancelamento agendado";
        }

        if ("active".equalsIgnoreCase(subscription.getStatus())) {
            return "Ativa";
        }

        return subscription.getStatus();

    } catch (Exception e) {
        e.printStackTrace();
        return "Não identificada";
    }
}

    public void carregarResumo() {
        try {
            ClienteIgreja cliente = getClienteLogadoSessao();
            if (cliente == null) {
                return;
            }

            if (cliente.getStripeCustomerId() == null || cliente.getStripeSubscriptionId() == null) {
                return;
            }

            resumo = stripeAssinaturaService.obterResumoAssinatura(
                    cliente.getStripeCustomerId(),
                    cliente.getStripeSubscriptionId()
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    
    public void cancelarAssinatura() {
    try {
        ClienteIgreja cliente = getClienteLogadoSessao();

        if (cliente == null) {
            Mensagem.erro("Cliente não encontrado na sessão.");
            return;
        }

        if (cliente.getStripeSubscriptionId() == null || cliente.getStripeSubscriptionId().isBlank()) {
            Mensagem.erro("Assinatura Stripe não vinculada.");
            return;
        }

        stripeAssinaturaService.cancelarAssinaturaNoFimDoPeriodo(cliente.getStripeSubscriptionId());

        cliente.setStatusAssinatura("CANCELADA");
        cliente = clienteIgrejaServico.atualizar(cliente);
        clienteIgrejaServico.flush();

        controleLogin.atualizarClienteLogadoSessao(cliente);
        carregarResumo();

        Mensagem.msg("Assinatura cancelada com sucesso. A cobrança será interrompida no fim do período.");

    } catch (Exception e) {
        e.printStackTrace();
        Mensagem.erro("Erro ao cancelar assinatura.");
    }
}
    

    public void cancelarAssinaturaReal() {
        try {
            ClienteIgreja cliente = getClienteLogadoSessao();

            if (cliente == null) {
                Mensagem.erro("Cliente não encontrado na sessão.");
                return;
            }

            if (cliente.getStripeSubscriptionId() == null || cliente.getStripeSubscriptionId().isBlank()) {
                Mensagem.erro("Assinatura Stripe não vinculada.");
                return;
            }

            stripeAssinaturaService.cancelarAssinaturaNoFimDoPeriodo(cliente.getStripeSubscriptionId());

            cliente.setStatusAssinatura("CANCELADA");
            cliente = clienteIgrejaServico.atualizar(cliente);
            clienteIgrejaServico.flush();

            controleLogin.atualizarClienteLogadoSessao(cliente);

            carregarResumo();
            Mensagem.msg("Assinatura cancelada com sucesso. A cobrança foi interrompida e não virá mais na proxima fatura.");

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.erro("Erro ao cancelar assinatura.");
        }
    }

    public void abrirPortalStripe() {
        try {
            ClienteIgreja cliente = getClienteLogadoSessao();

            if (cliente == null || cliente.getStripeCustomerId() == null || cliente.getStripeCustomerId().isBlank()) {
                Mensagem.erro("Cliente Stripe não encontrado.");
                return;
            }

            String url = stripeAssinaturaService.criarSessaoPortalCliente(cliente.getStripeCustomerId());

            FacesContext.getCurrentInstance().getExternalContext().redirect(url);

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.erro("Erro ao abrir o portal da Stripe.");
        }
    }
    
        public void reativarAssinatura() {
        try {
            ClienteIgreja cliente = getClienteLogado();

            if (cliente == null) {
                Mensagem.erro("Cliente não encontrado na sessão.");
                return;
            }

            if (cliente.getStripeSubscriptionId() == null || cliente.getStripeSubscriptionId().isBlank()) {
                Mensagem.erro("Assinatura Stripe não encontrada para este cliente.");
                return;
            }

            stripeAssinaturaService.reativarCancelamentoAgendado(cliente.getStripeSubscriptionId());

            cliente.setStatusAssinatura("ATIVA");
            cliente = clienteIgrejaServico.atualizar(cliente);

            atualizarClienteNaSessao(cliente);
            carregarResumo();

            Mensagem.msg("Assinatura reativada com sucesso.");

        } catch (Exception e) {
            e.printStackTrace();
            Mensagem.erro("Erro ao reativar assinatura.");
        }
    }

        public boolean isPodeReativar() {
    try {
        ClienteIgreja cliente = getClienteLogadoSessao();

        if (cliente == null) {
            return false;
        }

        if (cliente.getStripeSubscriptionId() == null || cliente.getStripeSubscriptionId().isBlank()) {
            return false;
        }

        Subscription subscription = Subscription.retrieve(cliente.getStripeSubscriptionId());

        return "active".equalsIgnoreCase(subscription.getStatus())
                && Boolean.TRUE.equals(subscription.getCancelAtPeriodEnd());

    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}
        
        public boolean isPrecisaNovaAssinatura() {
    try {
        ClienteIgreja cliente = getClienteLogadoSessao();

        if (cliente == null) {
            return false;
        }

        if (cliente.getStripeSubscriptionId() == null || cliente.getStripeSubscriptionId().isBlank()) {
            return true;
        }

        Subscription subscription = Subscription.retrieve(cliente.getStripeSubscriptionId());

        return "canceled".equalsIgnoreCase(subscription.getStatus());

    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}
        

    public String getValorPlanoFormatado() {
        if (resumo == null || resumo.getValor() == null) {
            return "Não identificado";
        }
        return String.format("R$ %.2f", resumo.getValor()).replace(".", ",");
    }

 public String getPeriodicidadePlano() {
    if (resumo == null || resumo.getPeriodicidade() == null) {
        return "Não identificado";
    }

    switch (resumo.getPeriodicidade().toLowerCase()) {
        case "month":
            return "Mensal";
        case "year":
            return "Anual";
        case "week":
            return "Semanal";
        case "day":
            return "Diário";
        default:
            return resumo.getPeriodicidade();
    }
}

    public String getFormaPagamentoTexto() {
        if (resumo == null || resumo.getFormaPagamento() == null) {
            return "Não identificado";
        }
        return resumo.getFormaPagamento();
    }
}

