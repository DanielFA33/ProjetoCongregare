
package com.br.congregare.cliente;

/**
 *
 * @author atdan
 */
import jakarta.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import pricipal.pessoa.pessoa.Usuario;

@Entity
@Table(name = "cliente_igreja")
public class ClienteIgreja implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

   
    private String nomeIgreja;
    
     
    private String cnpj;
    
      
    private String  telefone;
    
     
    private String email;
    
@Column(name = "schema_name")
private String schemaName;

@Column(name = "email_admin", unique = true, length = 255)
private String emailAdmin;

@Column(name = "nome_usuario_admin", unique = true, length = 255)
private String nomeUsuarioAdmin;

@Column(name = "stripe_customer_id", length = 100)
private String stripeCustomerId;

@Column(name = "stripe_subscription_id", length = 100)
private String stripeSubscriptionId;

private String statusAssinatura;

   // plano contratado (SaaS)
    private String plano;

    // status de assinatura
 
    

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL)
    private List<Usuario> usuarios = new ArrayList<>();
    
    

    public Long getId() {
        return id;
    }

    public String getNomeIgreja() {
        return nomeIgreja;
    }

    public void setNomeIgreja(String nomeIgreja) {
        this.nomeIgreja = nomeIgreja;
    }

    public List<Usuario> getUsuarios() {
        return usuarios;
    }

    public void setUsuarios(List<Usuario> usuarios) {
        this.usuarios = usuarios;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPlano() {
        return plano;
    }

    public void setPlano(String plano) {
        this.plano = plano;
    }

    public String getStatusAssinatura() {
        return statusAssinatura;
    }

    public void setStatusAssinatura(String statusAssinatura) {
        this.statusAssinatura = statusAssinatura;
    }

    public String getSchemaNome() {
        return schemaName;
    }

    public void setSchemaNome(String schemaNome) {
        this.schemaName = schemaNome;
    }

    public String getSchemaName() {
        return schemaName;
    }

    public void setSchemaName(String schemaName) {
        this.schemaName = schemaName;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmailAdmin() {
        return emailAdmin;
    }

    public void setEmailAdmin(String emailAdmin) {
        this.emailAdmin = emailAdmin;
    }

    public String getNomeUsuarioAdmin() {
        return nomeUsuarioAdmin;
    }

    public void setNomeUsuarioAdmin(String nomeUsuarioAdmin) {
        this.nomeUsuarioAdmin = nomeUsuarioAdmin;
    }

    public String getStripeCustomerId() {
        return stripeCustomerId;
    }

    public void setStripeCustomerId(String stripeCustomerId) {
        this.stripeCustomerId = stripeCustomerId;
    }

    public String getStripeSubscriptionId() {
        return stripeSubscriptionId;
    }

    public void setStripeSubscriptionId(String stripeSubscriptionId) {
        this.stripeSubscriptionId = stripeSubscriptionId;
    }


    
}
