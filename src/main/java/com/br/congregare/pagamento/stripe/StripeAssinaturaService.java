package com.br.congregare.pagamento.stripe;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import com.stripe.model.PaymentMethod;
import com.stripe.model.Subscription;
import com.stripe.param.CustomerRetrieveParams;
import com.stripe.param.PaymentMethodListParams;
import com.stripe.param.SubscriptionUpdateParams;
import com.stripe.exception.StripeException;
import com.stripe.model.Subscription;
import com.stripe.param.SubscriptionUpdateParams;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.Stateless;

@Stateless

public class StripeAssinaturaService {

    private static final String STRIPE_SECRET_KEY = "....sua chave aqui";
    private static final String PRICE_ID = "price_1TNfLkBlIBu0W3J6APNXCKcq"; 
         
private static final String SUCCESS_URL
        = "https://sistemacongregare.com.br/paginas/cadastroCliente.xhtml?checkout=success&session_id={CHECKOUT_SESSION_ID}&checkout_ref=%s";

private static final String CANCEL_URL
        = "https://sistemacongregare.com.br/paginas/cadastroCliente.xhtml?checkout=cancel";

private static final String PORTAL_RETURN_URL
        = "https://sistemacongregare.com.br/paginas/assinatura.xhtml";
    @PostConstruct
    public void init() {
        Stripe.apiKey = STRIPE_SECRET_KEY;
    }

    public void testarHttpsStripe() {
        try {
            java.net.URL url = new java.net.URL("https://api.stripe.com");
            javax.net.ssl.HttpsURLConnection con = (javax.net.ssl.HttpsURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            con.setConnectTimeout(10000);
            con.setReadTimeout(10000);

            System.out.println("Response code = " + con.getResponseCode());
            System.out.println("Cipher suite = " + con.getCipherSuite());
            System.out.println("Peer host = " + con.getURL());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String criarCheckoutAssinatura(String checkoutRef, String email, String nomeIgreja) throws StripeException {

        System.out.println("=== DEBUG JVM STRIPE ===");
        System.out.println("java.home = " + System.getProperty("java.home"));
        System.out.println("java.version = " + System.getProperty("java.version"));
        System.out.println("javax.net.ssl.trustStore = " + System.getProperty("javax.net.ssl.trustStore"));
        System.out.println("javax.net.ssl.trustStoreType = " + System.getProperty("javax.net.ssl.trustStoreType"));
        System.out.println("https.proxyHost = " + System.getProperty("https.proxyHost"));
        System.out.println("https.proxyPort = " + System.getProperty("https.proxyPort"));
        System.out.println("http.proxyHost = " + System.getProperty("http.proxyHost"));
        System.out.println("http.proxyPort = " + System.getProperty("http.proxyPort"));

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.SUBSCRIPTION)
                .setSuccessUrl(String.format(SUCCESS_URL, checkoutRef))
                .setCancelUrl(CANCEL_URL)
                .setClientReferenceId(checkoutRef)
                .putMetadata("checkout_ref", checkoutRef)
                .putMetadata("nome_igreja", nomeIgreja)
                .setCustomerEmail(email)
                
                  // ADICIONE ESTE BLOCO ABAIXO PARA O TRIAL
        .setSubscriptionData(
            SessionCreateParams.SubscriptionData.builder()
                .setTrialPeriodDays(7L) // Define aqui a quantidade de dias (ex: 7 dias)
                .build()
        )
        
                .addLineItem(
                        SessionCreateParams.LineItem.builder()
                                .setPrice(PRICE_ID)
                                .setQuantity(1L)
                                .build()
                )
                .build();

        com.stripe.model.checkout.Session session
                = com.stripe.model.checkout.Session.create(params);

        return session.getUrl();
    }

    public void reativarCancelamentoAgendado(String subscriptionId) throws StripeException {
        Subscription subscription = Subscription.retrieve(subscriptionId);

        SubscriptionUpdateParams params = SubscriptionUpdateParams.builder()
                .setCancelAtPeriodEnd(false)
                .build();

        subscription.update(params);
        
        
    }

    public String criarSessaoPortalCliente(String stripeCustomerId) throws StripeException {
        com.stripe.param.billingportal.SessionCreateParams params
                = com.stripe.param.billingportal.SessionCreateParams.builder()
                        .setCustomer(stripeCustomerId)
                        .setReturnUrl(PORTAL_RETURN_URL)
                        .build();

        com.stripe.model.billingportal.Session session
                = com.stripe.model.billingportal.Session.create(params);

        return session.getUrl();
    }

    public void cancelarAssinaturaReal(String subscriptionId) throws StripeException {
        Subscription subscription = Subscription.retrieve(subscriptionId);
        subscription.cancel();
    }

    public void reativarAssinaturaNaoCancelada(String subscriptionId) throws StripeException {
        Subscription subscription = Subscription.retrieve(subscriptionId);

        SubscriptionUpdateParams params = SubscriptionUpdateParams.builder()
                .setCancelAtPeriodEnd(false)
                .build();

        subscription.update(params);
    }
    
    
    public void cancelarAssinaturaNoFimDoPeriodo(String subscriptionId) throws StripeException {
    Subscription subscription = Subscription.retrieve(subscriptionId);

    SubscriptionUpdateParams params = SubscriptionUpdateParams.builder()
            .setCancelAtPeriodEnd(true)
            .build();

    subscription.update(params);
}

    public AssinaturaResumoDTO obterResumoAssinatura(String stripeCustomerId, String stripeSubscriptionId) throws StripeException {
        AssinaturaResumoDTO dto = new AssinaturaResumoDTO();

        Subscription subscription = Subscription.retrieve(stripeSubscriptionId);
        dto.setStatus(subscription.getStatus());

        if (subscription.getItems() != null
                && subscription.getItems().getData() != null
                && !subscription.getItems().getData().isEmpty()) {

            com.stripe.model.SubscriptionItem item = subscription.getItems().getData().get(0);
            com.stripe.model.Price price = item.getPrice();

            if (price != null && price.getUnitAmount() != null) {
                dto.setValor(price.getUnitAmount() / 100.0);
                dto.setMoeda(price.getCurrency());
            }

            if (price != null && price.getRecurring() != null) {
                dto.setPeriodicidade(price.getRecurring().getInterval());
            }
        }

        dto.setFormaPagamento(obterFormaPagamento(stripeCustomerId));
        return dto;
    }

    public StripeCheckoutDados buscarDadosCheckout(String sessionId) throws StripeException {
    com.stripe.model.checkout.Session session =
            com.stripe.model.checkout.Session.retrieve(sessionId);

    StripeCheckoutDados dados = new StripeCheckoutDados();
    dados.setSessionId(session.getId());
    dados.setCustomerId(session.getCustomer());
    dados.setSubscriptionId(session.getSubscription());

    return dados;
}
    
    public String obterFormaPagamento(String stripeCustomerId) throws StripeException {
        Customer customer = Customer.retrieve(
                stripeCustomerId,
                CustomerRetrieveParams.builder().addExpand("invoice_settings.default_payment_method").build(),
                null
        );

        if (customer.getInvoiceSettings() != null
                && customer.getInvoiceSettings().getDefaultPaymentMethodObject() != null) {

            PaymentMethod pm = customer.getInvoiceSettings().getDefaultPaymentMethodObject();

            if ("card".equalsIgnoreCase(pm.getType()) && pm.getCard() != null) {
                return pm.getCard().getBrand() + " final " + pm.getCard().getLast4();
            }
        }

        PaymentMethodListParams params = PaymentMethodListParams.builder()
                .setCustomer(stripeCustomerId)
                .setType(PaymentMethodListParams.Type.CARD)
                .build();

        var collection = PaymentMethod.list(params);

        if (collection != null && collection.getData() != null && !collection.getData().isEmpty()) {
            PaymentMethod pm = collection.getData().get(0);
            if (pm.getCard() != null) {
                return pm.getCard().getBrand() + " final " + pm.getCard().getLast4();
            }
        }

        return "Não identificado";
    }
}
