package congregare.congregare.utilitarios;

import jakarta.ejb.Stateless;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

@Stateless
public class EmailService {

    /**
     * Envia e-mail para qualquer SMTP com STARTTLS
     *
     * @param host SMTP host (ex: smtp.gmail.com, smtp.office365.com)
     * @param port Porta SMTP (587)
     * @param usuario E-mail do remetente
     * @param senhaApp Senha de app ou senha normal
     * @param destinatario E-mail do destinatário
     * @param assunto Assunto do e-mail
     * @param conteudoHtml Conteúdo em HTML
     */

    // =========================
    // CONFIGURAÇÃO FIXA DO SISTEMA
    // =========================
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final int SMTP_PORT = 587;

    private static final String EMAIL_REMETENTE = "congregaresistema@gmail.com";
    private static final String SENHA_APP = "jcukyhpftisimviu"; // senha de app do Gmail

   
    public void enviarRecuperacao(String emailDestino, String link) {

    String assunto = "Recuperação de Senha - Congregare";
String conteudo = String.format(
        "<h3>Recuperação de Senha</h3>" +
        "<p>Você solicitou a redefinição de senha.</p>" +
        "<p><a href=\"%s\">Clique aqui para redefinir</a></p>" +
        "<p>Este link expira em 30 minutos.</p>",
        link
);


    enviarEmail(
        "smtp.gmail.com",
        587,
        EMAIL_REMETENTE,
        SENHA_APP,
        emailDestino,
        assunto,
        conteudo
    );
}

    
private void enviarEmail(
        String host,
        int port,
        String emailRemetente,
        String senhaApp,
        String emailDestino,
        String assunto,
        String conteudoHtml
) {

Properties props = new Properties();
props.put("mail.smtp.auth", "true");
props.put("mail.smtp.starttls.enable", "true");
props.put("mail.smtp.starttls.required", "true");
props.put("mail.smtp.host", "smtp.gmail.com");
props.put("mail.smtp.port", "587");
props.put("mail.smtp.ssl.protocols", "TLSv1.2");


// 🔥 ISSO RESOLVE O PKIX
props.put("mail.smtp.ssl.trust", "smtp.gmail.com");

// (opcional, para debug)
props.put("mail.debug", "true");

    Session session = Session.getInstance(props,
        new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(emailRemetente, senhaApp);
            }
        });

    try {
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(emailRemetente));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(emailDestino));
        message.setSubject(assunto);
        message.setContent(conteudoHtml, "text/html; charset=UTF-8");

        Transport.send(message);

        System.out.println("✅ E-mail enviado para " + emailDestino);

    } catch (MessagingException e) {
        e.printStackTrace(); // 🔥 NÃO esconda isso
        throw new RuntimeException("Erro ao enviar e-mail", e);
    }
}

    public static String getSMTP_HOST() {
        return SMTP_HOST;
    }

    public static int getSMTP_PORT() {
        return SMTP_PORT;
    }

    public static String getEMAIL_REMETENTE() {
        return EMAIL_REMETENTE;
    }

    public static String getSENHA_APP() {
        return SENHA_APP;
    }

   
}


