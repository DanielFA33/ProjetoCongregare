/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package congregare.membro.controlador;

import com.br.congregare.cliente.ClienteIgreja;
import com.br.congregare.multitenati.TenantContext;
import com.br.congregare.security.TokenRecuperacao;
import congregare.congregare.utilitarios.EmailService;
import congregare.congregare.utilitarios.Mensagem;
import static congregare.congregare.utilitarios.Mensagem.mensagem;
import congregare.congregare.utilitarios.TokenRecuperacaoServico;
import congregare.congregare.utilitarios.UsuarioServico;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.util.UUID;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import pricipal.pessoa.pessoa.Usuario;

/**
 *
 * @author atdan
 */
@Named
@ViewScoped
public class RecuperarSenhaManager implements Serializable {

    private String valor;

    @EJB
    private UsuarioServico usuarioServico;
    
    @EJB
private ClienteIgrejaServico clienteIgrejaServico;

    @EJB
    private TokenRecuperacaoServico tokenServico;

    @EJB
    private EmailService emailService;
// Senhas de app configuradas
    
    private static final String EMAIL_REMETENTE = "congregaresistema@gmail.com";
    private static final String SENHA_APP = "jcukyhpftisimviu";
   
public void enviarLink() {
    try {
        // ===============================
        // 1️⃣ GARANTE CONTEXTO MASTER
        // ===============================
        TenantContext.clear();
        TenantContext.setTenant("public");

        // ===============================
        // 2️⃣ BUSCA CLIENTE NO MASTER
        // (emailAdmin ou CNPJ)
        // ===============================
        ClienteIgreja cliente = clienteIgrejaServico.buscarPorEmailAdminOuCnpj(valor);

        if (cliente == null) {
            // não revela se existe ou não
            Mensagem.msgAlerta("Se os dados estiverem corretos, enviaremos um link de recuperação.");
            return;
        }

        String schema = cliente.getSchemaNome();

        if (schema == null || schema.isBlank()) {
            Mensagem.erro("Igreja sem schema configurado.");
            return;
        }

        // ===============================
        // 3️⃣ ATIVA TENANT CORRETO
        // ===============================
        TenantContext.setTenant(schema);

        // ===============================
        // 4️⃣ BUSCA USUÁRIO NO TENANT
        // ===============================
        Usuario usuario;

        if (valor != null && valor.contains("@")) {
            usuario = usuarioServico.buscarPorEmail(valor);
        } else {
            usuario = usuarioServico.buscarPorNomeUsuario(cliente.getNomeUsuarioAdmin());
        }

        if (usuario == null) {
            Mensagem.msgAlerta("Se os dados estiverem corretos, enviaremos um link de recuperação.");
            return;
        }

        // ===============================
        // 5️⃣ GERA TOKEN
        // ===============================
        String token = UUID.randomUUID().toString();

        TokenRecuperacao tr = new TokenRecuperacao();
        tr.setToken(token);
        tr.setUsuario(usuario);
        tr.setExpiracao(
            Date.from(Instant.now().plus(30, ChronoUnit.MINUTES))
        );

        tokenServico.salvar(tr);

        // ===============================
        // 6️⃣ MONTA LINK
        // ===============================
        String link = "http://sistemacongregare.com.br/paginas/recuperarNovasenha.xhtml?token=" + token;

        // ===============================
        // 7️⃣ ENVIA EMAIL (MANTIDO)
        // ===============================
        emailService.enviarRecuperacao(usuario.getEmail(), link);

        // ===============================
        // 8️⃣ FEEDBACK
        // ===============================
        Mensagem.msg("Link de recuperação enviado com sucesso para seu e-mail.");

    } catch (Exception e) {
        e.printStackTrace();
        Mensagem.erro("Erro ao processar a recuperação de senha.");
    } finally {
        // ===============================
        // LIMPEZA DE CONTEXTO
        // ===============================
        TenantContext.clear();
    }
}


    public String getValor() {
        return valor;
    }

    public void setValor(String valor) {
        this.valor = valor;
    }

    public UsuarioServico getUsuarioServico() {
        return usuarioServico;
    }

    public void setUsuarioServico(UsuarioServico usuarioServico) {
        this.usuarioServico = usuarioServico;
    }

    public TokenRecuperacaoServico getTokenServico() {
        return tokenServico;
    }

    public void setTokenServico(TokenRecuperacaoServico tokenServico) {
        this.tokenServico = tokenServico;
    }

    public EmailService getEmailService() {
        return emailService;
    }

    public void setEmailService(EmailService emailService) {
        this.emailService = emailService;
    }

    public static String getEMAIL_REMETENTE() {
        return EMAIL_REMETENTE;
    }

    public static String getSENHA_APP() {
        return SENHA_APP;
    }
    
    
}
