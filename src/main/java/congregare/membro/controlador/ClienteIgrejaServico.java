/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package congregare.membro.controlador;

/**
 *
 * @author atdan
 */


import com.br.congregare.cliente.ClienteIgreja;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class ClienteIgrejaServico {

    @PersistenceContext
    private EntityManager em;

    public void salvar(ClienteIgreja cliente) {
        em.persist(cliente);
    }

      public ClienteIgreja atualizar(ClienteIgreja cliente) {
        return em.merge(cliente);
    }
    
       public void flush() {
        em.flush();
    }

     public boolean existeEmailAdmin(String email) {
    try {
        if (email == null || email.isBlank()) {
            return false;
        }

        Long count = em.createQuery(
            "SELECT COUNT(c) FROM ClienteIgreja c WHERE LOWER(c.emailAdmin) = :email",
            Long.class
        )
        .setParameter("email", email.trim().toLowerCase())
        .getSingleResult();

        return count > 0;

    } catch (Exception e) {
        e.printStackTrace();
        throw new RuntimeException("Erro ao verificar e-mail admin", e);
    }
}
     
     public ClienteIgreja buscarPorStripeSubscriptionId(String subscriptionId) {
    try {
        return em.createQuery(
                "SELECT c FROM ClienteIgreja c WHERE c.stripeSubscriptionId = :sub",
                ClienteIgreja.class
        )
        .setParameter("sub", subscriptionId)
        .getSingleResult();
    } catch (Exception e) {
        return null;
    }
}

     
     public ClienteIgreja buscarPorEmailAdminOuCnpj(String valor) {
    try {
        return em.createQuery(
            "SELECT c FROM ClienteIgreja c " +
            "WHERE LOWER(c.emailAdmin) = LOWER(:valor) " +
            "   OR c.cnpj = :valor",
            ClienteIgreja.class
        )
        .setParameter("valor", valor.trim())
        .getSingleResult();

    } catch (NoResultException e) {
        return null;
    }
}
     
     
public ClienteIgreja buscarPorSchemaNome(String schemaNome) {
    try {
        return em.createQuery(
            "SELECT c FROM ClienteIgreja c WHERE c.schemaName = :schema",
            ClienteIgreja.class
        )
        .setParameter("schema", schemaNome)
        .getSingleResult();
    } catch (NoResultException e) {
        return null;
    }
}  
public boolean existeNomeUsuarioAdmin(String nomeUsuario) {
    try {
        if (nomeUsuario == null || nomeUsuario.isBlank()) {
            return false;
        }

        Long count = em.createQuery(
            "SELECT COUNT(c) FROM ClienteIgreja c WHERE LOWER(c.nomeUsuarioAdmin) = :nome",
            Long.class
        )
        .setParameter("nome", nomeUsuario.trim().toLowerCase())
        .getSingleResult();

        return count > 0;

    } catch (Exception e) {
        e.printStackTrace();
        throw new RuntimeException("Erro ao verificar nome de usuário admin", e);
    }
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


       public ClienteIgreja buscarPorSchema(String schema) {
    try {
        return em.createQuery(
                "SELECT c FROM ClienteIgreja c WHERE c.schemaName = :s",
                ClienteIgreja.class)
                .setParameter("s", schema)
                .getSingleResult();
    } catch (NoResultException e) {
        return null;
    }
}
       

    public List<ClienteIgreja> listar() {
        return em.createQuery("SELECT c FROM ClienteIgreja c", ClienteIgreja.class).getResultList();
    }
    

    public ClienteIgreja buscarPorCnpj(String cnpj) {
    try {
        return em.createQuery(
            "SELECT c FROM ClienteIgreja c WHERE c.cnpj = :cnpj",
            ClienteIgreja.class)
            .setParameter("cnpj", cnpj)
            .setMaxResults(1)
            .getResultStream()
            .findFirst()
            .orElse(null);
    } catch (Exception e) {
        throw new RuntimeException("Erro ao buscar cliente por CNPJ", e);
    }
}
    public ClienteIgreja buscarPorUsuario(String nomeUsuario) {
    try {
        // Não use JOIN com usuarios, pois eles estão em schemas diferentes.
        // Use a coluna de referência que está na própria tabela ClienteIgreja.
        return em.createQuery(
            "SELECT c FROM ClienteIgreja c WHERE LOWER(c.nomeUsuarioAdmin) = :nome",
            ClienteIgreja.class)
            .setParameter("nome", nomeUsuario.trim().toLowerCase())
            .getSingleResult();
    } catch (NoResultException e) {
        // Se não achou pelo admin, pode tentar buscar pelo e-mail se quiser
        return null;
    } catch (Exception e) {
        e.printStackTrace();
        return null;
    }
}



    
}
