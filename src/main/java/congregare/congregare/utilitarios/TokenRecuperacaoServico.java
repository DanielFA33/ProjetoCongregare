package congregare.congregare.utilitarios;

import com.br.congregare.multitenati.TenantContext;
import com.br.congregare.security.TokenRecuperacao;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Date;
import pricipal.pessoa.pessoa.Usuario;

@Stateless
public class TokenRecuperacaoServico {

    @PersistenceContext
    private EntityManager em;

    private void validarTenant(String tenant) {
        if (tenant == null || tenant.isBlank() || "public".equalsIgnoreCase(tenant)) {
            throw new IllegalStateException("Tenant inválido para a operação: " + tenant);
        }

        if (!tenant.matches("[a-zA-Z0-9_]+")) {
            throw new IllegalStateException("Tenant inválido: caracteres não permitidos.");
        }
    }

    private void aplicarTenantNoJPA() {
        String tenant = TenantContext.getTenant();
        validarTenant(tenant);

        em.joinTransaction();
        em.createNativeQuery("SET LOCAL search_path TO " + tenant + ", public").executeUpdate();
    }

    public void salvar(TokenRecuperacao token) {
        aplicarTenantNoJPA();

        if (token.getUsuario() != null && token.getUsuario().getId() != null) {
            Usuario usuarioGerenciado = em.find(Usuario.class, token.getUsuario().getId());
            token.setUsuario(usuarioGerenciado);
        }

        em.persist(token);
        em.flush();
    }

    public void flush() {
        aplicarTenantNoJPA();
        em.flush();
    }

    public TokenRecuperacao buscarValido(String token) {
        try {
            aplicarTenantNoJPA();

            return em.createQuery(
                "SELECT t FROM TokenRecuperacao t " +
                "WHERE t.token = :token " +
                "AND t.usado = false " +
                "AND t.expiracao > :agora",
                TokenRecuperacao.class
            )
            .setParameter("token", token)
            .setParameter("agora", new Date())
            .getSingleResult();

        } catch (Exception e) {
            return null;
        }
    }

    public TokenRecuperacao atualizar(TokenRecuperacao token) {
        aplicarTenantNoJPA();
        return em.merge(token);
    }

    public void marcarComoUsado(TokenRecuperacao token) {
        aplicarTenantNoJPA();
        token.setUsado(true);
        em.merge(token);
        em.flush();
    }

    public void limparTokensExpirados() {
        aplicarTenantNoJPA();

        em.createQuery(
            "DELETE FROM TokenRecuperacao t WHERE t.expiracao < :agora"
        )
        .setParameter("agora", new Date())
        .executeUpdate();

        em.flush();
    }
}