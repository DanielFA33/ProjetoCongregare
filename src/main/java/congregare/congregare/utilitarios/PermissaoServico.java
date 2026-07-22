/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package congregare.congregare.utilitarios;

import com.br.congregare.multitenati.TenantContext;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import membro.membro.generico.ServicoGenerico;
import pricipal.pessoa.pessoa.Permissao;


/**
 *
 * @author atdan
 */
@Stateless
public class PermissaoServico  extends ServicoGenerico<Permissao> {
    
    
     @PersistenceContext
    private EntityManager em;

         public PermissaoServico() {
        super(Permissao.class);
    }
    
    // Salvar ou atualizar uma permissão
    public void salvar(Permissao permissao) {
        aplicarTenantNoJPA();
        if (permissao.getNome() == null) {
            em.persist(permissao);
        } else {
            em.merge(permissao);
        }
    }

//    public void salvar(Permissao permissao) {
//        aplicarTenantNoJPA();
//        em.persist(permissao);
//    }
    // Buscar por ID
    public Permissao buscarPorIdpermissao(Long id) {
        return em.find(Permissao.class, id);
    }

    // Listar todas as permissões
    public List<Permissao> listarTodas() {
        return em.createQuery("SELECT p FROM Permissao p", Permissao.class).getResultList();
    }

    // Remover
    public void remover(Permissao permissao) {
        aplicarTenantNoJPA();
        Permissao p = em.find(Permissao.class, permissao.getNome());
        if (p != null) {
            em.remove(p);
        }
    }
    
    
    
    
     private void validarTenant(String tenant) {
        if (tenant == null || tenant.isBlank() || "public".equalsIgnoreCase(tenant)) {
            throw new IllegalStateException("Tenant inválido: " + tenant);
        }

        if (!tenant.matches("[a-zA-Z0-9_]+")) {
            throw new IllegalStateException("Tenant inválido.");
        }
    }

    private void aplicarTenantNoJPA() {
        String tenant = TenantContext.getTenant();
        validarTenant(tenant);

        em.joinTransaction();
        em.createNativeQuery("SET LOCAL search_path TO " + tenant + ", public").executeUpdate();
    }
    
    public Permissao buscarPorNome(String nome) {
    try {
        aplicarTenantNoJPA();

        return em.createQuery(
            "SELECT p FROM Permissao p WHERE p.nome = :nome",
            Permissao.class
        )
        .setParameter("nome", nome)
        .getSingleResult();

    } catch (Exception e) {
        return null;
    }
}
    
//    public Permissao buscarPorNome(String nome) {
//    try {
//        return em.createQuery(
//            "SELECT p FROM Permissao p WHERE p.nome = :nome", Permissao.class)
//            .setParameter("nome", nome)
//            .getSingleResult();
//    } catch (Exception e) {
//        return null;
//    }
//}

    public void flush() {
        aplicarTenantNoJPA();
    em.flush();
}
}
