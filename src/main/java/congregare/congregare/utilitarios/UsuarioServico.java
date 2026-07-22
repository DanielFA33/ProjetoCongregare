package congregare.congregare.utilitarios;


import com.br.congregare.cliente.ClienteIgreja;
import com.br.congregare.multitenati.TenantContext;
import com.br.congregare.security.PasswordUtil;
import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import javax.sql.DataSource;
import pricipal.pessoa.pessoa.Permissao;
import pricipal.pessoa.pessoa.Usuario;

@Stateless
public class UsuarioServico {

     @Resource(lookup = "jdbc/congregare")
    private DataSource dataSource;

    
    @PersistenceContext
    private EntityManager em;

    /* =========================
       CRUD
       ========================= */
public void salvarUsuario(Usuario usuario) {
    aplicarTenantNoJPA();
    em.merge(usuario); 
}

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
    

public void flush() {
    aplicarTenantNoJPA();
    em.flush();
}
   
public void limparCache() {
  
    try {
        if (em != null && em.isOpen()) {
            em.clear(); // Limpa o cache de primeiro nível do Hibernate/EclipseLink
        }
    } catch (Exception e) {
        System.err.println("Erro ao limpar cache do EntityManager: " + e.getMessage());
    }
}


    public void atualizar(Usuario usuario) {
        aplicarTenantNoJPA();
        em.merge(usuario);
    }
    
    public boolean existeUsuario(String nomeUsuario) {
        aplicarTenantNoJPA();
    String schema = TenantContext.getTenant();
    if (schema == null || schema.isBlank()) {
        throw new RuntimeException("Tenant não definido.");
    }

    if (!schema.matches("[a-zA-Z0-9_]+")) {
        throw new RuntimeException("Tenant inválido.");
    }

    String sql = "SELECT 1 FROM " + schema + ".usuario WHERE nome_usuario = ?";

    try (Connection conn = dataSource.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, nomeUsuario);

        try (ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }

    } catch (SQLException e) {
        throw new RuntimeException("Erro ao verificar usuário existente", e);
    }
}

    public boolean existeEmail(String email) {
        aplicarTenantNoJPA();
    String schema = TenantContext.getTenant();
    if (schema == null || schema.isBlank()) {
        throw new RuntimeException("Tenant não definido.");
    }

    if (!schema.matches("[a-zA-Z0-9_]+")) {
        throw new RuntimeException("Tenant inválido.");
    }

    String sql = "SELECT 1 FROM " + schema + ".usuario WHERE email = ?";

    try (Connection conn = dataSource.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, email);

        try (ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }

    } catch (SQLException e) {
        throw new RuntimeException("Erro ao verificar e-mail existente", e);
    }
}
    
    public Usuario autenticar(String login, String senha) {
    try {
        aplicarTenantNoJPA();

        Usuario u = em.createQuery(
                "SELECT u FROM Usuario u WHERE u.nomeusuario = :l",
                Usuario.class)
                .setParameter("l", login.trim())
                .getSingleResult();

        String senhaBanco = u.getSenha() != null ? u.getSenha().trim() : "";
        String senhaDigitada = senha != null ? senha.trim() : "";

        if (senhaBanco.equals(senhaDigitada)) {
            return u;
        }

        return null;

    } catch (NoResultException e) {
        return null;
    }
}
    
//    
//    public Usuario autenticar(String login, String senha) {
//    try {
//        aplicarTenantNoJPA();
//
//        Usuario u = em.createQuery(
//                "SELECT u FROM Usuario u WHERE u.nomeusuario = :l",
//                Usuario.class)
//                .setParameter("l", login.trim())
//                .getSingleResult();
//
//        String senhaBanco = u.getSenha() != null ? u.getSenha().trim() : "";
//        String senhaDigitada = senha != null ? senha.trim() : "";
//
//        if (senhaBanco.equals(senhaDigitada)) {
//            return u;
//        }
//
//        return null;
//
//    } catch (NoResultException e) {
//        return null;
//    }
//}
//    
//    public Usuario autenticar(String login, String senha) {
//    try {
//        aplicarTenantNoJPA();
//
//        Usuario u = em.createQuery(
//                "SELECT u FROM Usuario u WHERE u.nomeusuario = :l",
//                Usuario.class)
//                .setParameter("l", login)
//                .getSingleResult();
//
//        String senhaBanco = u.getSenha() != null ? u.getSenha().trim() : "";
//        String senhaDigitada = senha != null ? senha.trim() : "";
//
//        if (senhaBanco.equals(senhaDigitada)) {
//            return u;
//        }

        // se você estiver usando hash em algum caso:
        // if (PasswordUtil.check(senhaDigitada, senhaBanco)) return u;

//        return null;
//
//    } catch (NoResultException e) {
//        return null;
//    }
//}

//public Usuario autenticar(String login, String senha) {
//    try {
//        aplicarTenantNoJPA();
//
//        return em.createQuery(
//                "SELECT u FROM Usuario u WHERE u.nomeusuario = :l AND u.senha = :s",
//                Usuario.class)
//                .setParameter("l", login)
//                .setParameter("s", senha)
//                .getSingleResult();
//
//    } catch (NoResultException e) {
//        return null;
//    }
//}
//    

public Usuario buscarPorEmailOuCnpj(String emailOuCnpj) {

    String tenant = TenantContext.getTenant();

    try {
        // 🔥 SE estiver no public, NÃO aplica tenant
        if (tenant != null && !"public".equalsIgnoreCase(tenant)) {
            aplicarTenantNoJPA();
        }

        return em.createQuery(
            "SELECT u FROM Usuario u " +
            "JOIN u.cliente c " +
            "WHERE LOWER(u.email) = LOWER(:valor) " +
            "   OR c.cnpj = :valor",
            Usuario.class
        )
        .setParameter("valor", emailOuCnpj)
        .getSingleResult();

    } catch (Exception e) {
        return null;
    }
}


   

    public Usuario atualizarUsuario(Usuario usuario) {
        aplicarTenantNoJPA();
        return em.merge(usuario);
    }

    public void excluirUsuario(Long idUsuario) {
        aplicarTenantNoJPA();
        Usuario usuario = em.find(Usuario.class, idUsuario);
        if (usuario != null) {
            em.remove(usuario);
        }
    }

    /* =========================
       BUSCAS BÁSICAS
       ========================= */

    public Usuario buscarPorId(Long id) {
        aplicarTenantNoJPA();
        return em.find(Usuario.class, id);
    }


    public Usuario buscarPorUsername(String username) {
        aplicarTenantNoJPA();
        try {
            return em.createQuery(
                    "SELECT u FROM Usuario u WHERE u.username = :username",
                    Usuario.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }

    public Usuario buscarPorEmail(String email) {
        aplicarTenantNoJPA();
        try {
            return em.createQuery(
                    "SELECT u FROM Usuario u WHERE u.email = :email",
                    Usuario.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }
    

    public List<Usuario> buscarPorNome(String nome, ClienteIgreja cliente) {
        aplicarTenantNoJPA();

    if (cliente == null) {
        throw new IllegalArgumentException("Cliente não pode ser null");
    }

    if (nome == null || nome.trim().isEmpty()) {
        return buscarUsuariosPorCliente(cliente);
    }

    return em.createQuery(
        "SELECT u FROM Usuario u " +
        "WHERE u.cliente = :cliente " +
        "AND LOWER(u.nomeusuario) LIKE LOWER(:nome) " +
        "ORDER BY u.nomeusuario",
        Usuario.class
    )
    .setParameter("cliente", cliente)
    .setParameter("nome", "%" + nome.toLowerCase() + "%")
    .getResultList();
}


    public Usuario buscarPorStripeCustomerId(String customerId) {
        aplicarTenantNoJPA();
        try {
            return em.createQuery(
                    "SELECT u FROM Usuario u WHERE u.stripeCustomerId = :cid",
                    Usuario.class)
                    .setParameter("cid", customerId)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }

    /* =========================
       LISTAGENS
       ========================= */
    
    public List<Usuario> buscarUsuariosPorCliente(ClienteIgreja cliente) {
        aplicarTenantNoJPA();
    return em.createQuery(
        "SELECT u FROM Usuario u " +
        "WHERE u.cliente = :cliente " +
        "ORDER BY u.nomeusuario",
        Usuario.class
    )
    .setParameter("cliente", cliente)
    .getResultList();
}

 

 public Usuario buscarPorNomeUsuario(String nomeUsuario) {
     aplicarTenantNoJPA();
    try {
        return em.createQuery(
            "SELECT u FROM Usuario u WHERE u.nomeusuario = :nome",
            Usuario.class
        )
        .setParameter("nome", nomeUsuario)
        .getSingleResult();
    } catch (Exception e) {
        return null;
    }
}
 
 public ClienteIgreja buscarPorUsuario(String nomeUsuario) {
  
    try {
        return em.createQuery(
            "SELECT c FROM ClienteIgreja c JOIN c.usuarios u " +
            "WHERE u.nomeusuario = :nome",
            ClienteIgreja.class)
            .setParameter("nome", nomeUsuario)
            .getSingleResult();
    } catch (NoResultException e) {
        return null;
    }
}


    public List<Usuario> buscarPorPermissao(String nomePermissao) {
        aplicarTenantNoJPA();
        return em.createQuery(
                "SELECT DISTINCT u FROM Usuario u JOIN u.permissoes p WHERE p.nome = :nome",
                Usuario.class)
                .setParameter("nome", nomePermissao)
                .getResultList();
    }

    public List<Permissao> buscarTodasPermissoes() {
        aplicarTenantNoJPA();
        return em.createQuery(
                "SELECT p FROM Permissao p ORDER BY p.nome",
                Permissao.class)
                .getResultList();
    }

    /* =========================
       ATUALIZAÇÕES ESPECÍFICAS
       ========================= */

    public void atualizarStatusAssinatura(Long usuarioId, SubscriptionStatus status) {
        aplicarTenantNoJPA();
        Usuario usuario = em.find(Usuario.class, usuarioId);
        if (usuario != null) {
            usuario.setSubscriptionStatus(status);
            em.merge(usuario);
        }
    }
}
