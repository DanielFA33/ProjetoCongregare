/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.br.congregare.pagamento.stripe;

/**
 *
 * @author atdan
 */
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import congregare.membro.controlador.ClienteIgrejaServico;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.stream.Collectors;

@WebServlet("/stripe/webhook")
public class StripeWebhookServlet extends HttpServlet {

    private static final String STRIPE_SECRET_KEY = "SUA_SECRET_KEY_AQUI";
    private static final String STRIPE_WEBHOOK_SECRET = "SEU_WEBHOOK_SECRET_AQUI";

    @EJB
    private CadastroPendenteAssinaturaServico cadastroPendenteServico;

    @EJB
    private ClienteIgrejaServico clienteIgrejaServico;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Stripe.apiKey = STRIPE_SECRET_KEY;

        String payload;
        try (BufferedReader reader = request.getReader()) {
            payload = reader.lines().collect(Collectors.joining("\n"));
        }

        String sigHeader = request.getHeader("Stripe-Signature");

        Event event;
        try {
            event = Webhook.constructEvent(payload, sigHeader, STRIPE_WEBHOOK_SECRET);
        } catch (SignatureVerificationException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
          switch (event.getType()) {

    case "checkout.session.completed":
        tratarCheckoutCompleted(event);
        break;

    case "customer.subscription.deleted":
        tratarSubscriptionDeleted(event);
        break;

    case "customer.subscription.updated":
        tratarSubscriptionUpdated(event);
        break;

    default:
        // ignora os demais
        break;
}

            response.setStatus(HttpServletResponse.SC_OK);

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void tratarCheckoutCompleted(Event event) throws Exception {
        Session session = (Session) event.getDataObjectDeserializer()
                .getObject()
                .orElse(null);

        if (session == null) {
            return;
        }

        String checkoutRef = session.getClientReferenceId();

        if ((checkoutRef == null || checkoutRef.isBlank())
                && session.getMetadata() != null) {
            checkoutRef = session.getMetadata().get("checkout_ref");
        }

        if (checkoutRef == null || checkoutRef.isBlank()) {
            return;
        }

        CadastroPendenteAssinatura pendente = cadastroPendenteServico.buscarPorCheckoutRef(checkoutRef);
        if (pendente == null) {
            return;
        }

        pendente.setStripeCustomerId(session.getCustomer());
        pendente.setStripeSubscriptionId(session.getSubscription());
        pendente.setStatus("PAGO");
        cadastroPendenteServico.atualizar(pendente);
    }

    private void tratarSubscriptionDeleted(Event event) {
        com.stripe.model.Subscription subscription =
                (com.stripe.model.Subscription) event.getDataObjectDeserializer()
                        .getObject()
                        .orElse(null);

        if (subscription == null) {
            return;
        }

        var cliente = clienteIgrejaServico.buscarPorStripeSubscriptionId(subscription.getId());
        if (cliente != null) {
            cliente.setStatusAssinatura("CANCELADA");
            clienteIgrejaServico.atualizar(cliente);
            clienteIgrejaServico.flush();
        }
    }

    private void tratarSubscriptionUpdated(Event event) {
        com.stripe.model.Subscription subscription =
                (com.stripe.model.Subscription) event.getDataObjectDeserializer()
                        .getObject()
                        .orElse(null);

        if (subscription == null) {
            return;
        }

        var cliente = clienteIgrejaServico.buscarPorStripeSubscriptionId(subscription.getId());
        if (cliente != null) {
            if ("active".equalsIgnoreCase(subscription.getStatus())) {
                cliente.setStatusAssinatura("ATIVA");
            } else if ("canceled".equalsIgnoreCase(subscription.getStatus())) {
                cliente.setStatusAssinatura("CANCELADA");
            } else {
                cliente.setStatusAssinatura(subscription.getStatus().toUpperCase());
            }

            clienteIgrejaServico.atualizar(cliente);
            clienteIgrejaServico.flush();
        }
    }
}