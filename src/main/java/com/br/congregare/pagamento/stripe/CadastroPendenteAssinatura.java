/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.br.congregare.pagamento.stripe;

/**
 *
 * @author atdan
 */
import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "cadastro_pendente_assinatura")
public class CadastroPendenteAssinatura implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "checkout_ref", nullable = false, unique = true, length = 100)
    private String checkoutRef;

    @Column(name = "nome_igreja", nullable = false)
    private String nomeIgreja;

    @Column(nullable = false)
    private String cnpj;

    private String telefone;

    @Column(name = "admin_usuario", nullable = false)
    private String adminUsuario;

    @Column(name = "admin_nome", nullable = false)
    private String adminNome;

    @Column(name = "admin_email", nullable = false)
    private String adminEmail;

    @Column(name = "admin_senha", nullable = false)
    private String adminSenha;

    @Column(name = "stripe_customer_id")
    private String stripeCustomerId;

    @Column(name = "stripe_subscription_id")
    private String stripeSubscriptionId;

    @Column(nullable = false)
    private String status; // PENDENTE, PAGO, CONCLUIDO, CANCELADO

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "data_criacao", nullable = false)
    private Date dataCriacao;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "data_atualizacao")
    private Date dataAtualizacao;

    // getters e setters
    public Long getId() { return id; }

    public String getCheckoutRef() { return checkoutRef; }
    public void setCheckoutRef(String checkoutRef) { this.checkoutRef = checkoutRef; }

    public String getNomeIgreja() { return nomeIgreja; }
    public void setNomeIgreja(String nomeIgreja) { this.nomeIgreja = nomeIgreja; }

    public String getCnpj() { return cnpj; }
    public void setCnpj(String cnpj) { this.cnpj = cnpj; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getAdminUsuario() { return adminUsuario; }
    public void setAdminUsuario(String adminUsuario) { this.adminUsuario = adminUsuario; }

    public String getAdminNome() { return adminNome; }
    public void setAdminNome(String adminNome) { this.adminNome = adminNome; }

    public String getAdminEmail() { return adminEmail; }
    public void setAdminEmail(String adminEmail) { this.adminEmail = adminEmail; }

    public String getAdminSenha() { return adminSenha; }
    public void setAdminSenha(String adminSenha) { this.adminSenha = adminSenha; }

    public String getStripeCustomerId() { return stripeCustomerId; }
    public void setStripeCustomerId(String stripeCustomerId) { this.stripeCustomerId = stripeCustomerId; }

    public String getStripeSubscriptionId() { return stripeSubscriptionId; }
    public void setStripeSubscriptionId(String stripeSubscriptionId) { this.stripeSubscriptionId = stripeSubscriptionId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(Date dataCriacao) { this.dataCriacao = dataCriacao; }

    public Date getDataAtualizacao() { return dataAtualizacao; }
    public void setDataAtualizacao(Date dataAtualizacao) { this.dataAtualizacao = dataAtualizacao; }
}