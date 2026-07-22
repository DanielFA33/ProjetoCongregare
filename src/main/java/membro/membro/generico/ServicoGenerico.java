/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package membro.membro.generico;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import aluno.congregare.pricipal.Aluno;
import pricipal.pessoa.pessoa.Dizimo;
import aluno.congregare.pricipal.Professor;
import com.br.congregare.multitenati.TenantContext;
import com.br.congregare.multitenati.TenantInterceptor;
import jakarta.ejb.Stateless;
import jakarta.interceptor.Interceptors;


import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Statement;
import java.util.Date;
import pricipal.pessoa.pessoa.Congregacao;
import pricipal.pessoa.pessoa.Endereco;
import pricipal.pessoa.pessoa.FechamentoDiario;
import pricipal.pessoa.pessoa.Igreja;
import pricipal.pessoa.pessoa.Membro;
import pricipal.pessoa.pessoa.Missao;
import pricipal.pessoa.pessoa.Ofertas;
import pricipal.pessoa.pessoa.Permissao;
import pricipal.pessoa.pessoa.Saida;

/**
 *
 * @author atdan
 */

@Stateless
@Interceptors(TenantInterceptor.class)
public class ServicoGenerico<T> {

    private Class<T> entidade;

   @PersistenceContext(unitName = "my_persistence_unit")
    protected EntityManager em;

    public ServicoGenerico(Class<T> entidade) {
        this.entidade = entidade;

    }

    public ServicoGenerico() {
    }
    
    public void salvarMembrocomEndereco(Membro membro) {
    try {
        aplicarTenantNoJPA();

        Endereco end = membro.getEndereco();
        membro.setEndereco(null);

        if (membro.getId() == null) {
            em.persist(membro);
        } else {
            membro = em.merge(membro);
        }

        em.flush();

        if (end != null) {
            end.setMembro(membro);
            end.setCliente(membro.getCliente());
            end.setTenantId(membro.getTenantId());

            em.persist(end);
            em.flush();
        }

        membro.setEndereco(end);

    } catch (Exception e) {
        throw new RuntimeException("Erro ao salvar membro no tenant", e);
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
    em.createNativeQuery("SET LOCAL search_path TO " + tenant + ", public")
      .executeUpdate();
}

    public void salvarAluno(T entidade) {
        em.persist(entidade);
    }   
     public void salvarProfessor(Professor professor) {
        em.persist(professor);
    }   
     
     public void salvarUsuario(T entidade){
                em.persist(entidade);
     }
     
      public void salvarFuncionario(T entidade){
                em.persist(entidade);
     }
      
      

    public void salvar(Dizimo dizimo) {
        em.merge(dizimo);
    }
    
     public void salvarOferta(Ofertas oferta){
                em.merge(oferta);
     }
     
     
       public void saida(T entidade){
                em.merge(entidade);
     }
    
     public void salvarMissao(Missao missao){
                em.merge(missao);
     }
     
     
     
  
     
public void salvarFechamento(FechamentoDiario fechamento) {
    em.persist(fechamento);
}

public void salvarIgreja(Igreja igreja){
em.persist(igreja);

}
 
     
      public void salvarOfertas(Ofertas oferta) {
        if (oferta.getValor() ==null) {
            throw new IllegalArgumentException("O valor da oferta deve ser maior que zero.");
        }
        if (oferta.getCongregacao() == null) {
            throw new IllegalArgumentException("A congregação deve ser informada.");
        }
        em.persist(oferta);
    }

    public void salvarMissoes(Missao missao) {
        if (missao.getValor()==null) {
            throw new IllegalArgumentException("O valor da missão deve ser maior que zero.");
        }
        if (missao.getCongregacao() == null) {
            throw new IllegalArgumentException("A congregação deve ser informada.");
        }
        em.merge(missao);
    }
    
//      public void salvarMissoes(Missao missao) {
//    // Verifica se o valor é menor ou igual a zero
//    if (missao.getValor() <= 0) {
//        throw new IllegalArgumentException("O valor da missão deve ser maior que zero.");
//    }
//    if (missao.getCongregacao() == null) {
//        throw new IllegalArgumentException("A congregação deve ser informada.");
//    }
//    em.merge(missao);
//}


      
    public void salvarCongregacao(Congregacao congregacao) {
    aplicarTenantNoJPA();

    if (congregacao.getEndereco() != null) {
        congregacao.getEndereco().setMembro(null);
        congregacao.getEndereco().setCongregacao(congregacao);
    }

    em.persist(congregacao);
    em.flush();
}

      public void salvarFechamentoDiario(FechamentoDiario fechamento) {
        em.persist(fechamento);
    }
      
       public void salvarSaida(Saida saida) {
        em.persist(saida);
    }   
       
       
        public void salvar(FechamentoDiario fechamento) {
        em.persist(fechamento);
    }

   public void salvarFoto(T entidade) {
        em.persist(entidade);
    }  
      
   public Permissao atualizarPermissao(Permissao permissao) {
    return em.merge(permissao); // O merge retorna a instância gerenciada
}


//    public void atualizar(T entidade) {
//        em.merge(entidade);
//
//    }
   
public void atualizar(T entidade) {
    aplicarTenantNoJPA();
    em.merge(entidade);
    em.flush();
}

    public void remover(T entidade) {
        em.remove(entidade);

    }
    
public void excluirUsuario(T entidade) {
    T entidadeGerenciada = em.merge(entidade);
    em.remove(entidadeGerenciada);
}

    

public Membro buscarComDizimos(Long id) {
    return em.createQuery(
        "SELECT m FROM Membro m LEFT JOIN FETCH m.dizimos WHERE m.id = :id", Membro.class)
        .setParameter("id", id)
        .getSingleResult();
}

public List<Dizimo> buscarPorMembro(Long idMembro) {
    return em.createQuery(
        "SELECT d FROM Dizimo d WHERE d.ativo = true AND d.membro.id = :idMembro", Dizimo.class)
        .setParameter("idMembro", idMembro)
        .getResultList();
}


public List<Dizimo> buscarPorMembro1(Long membroId) {
    return em.createQuery(
        "SELECT d FROM Dizimo d WHERE d.membro.id = :membroId AND d.ativo = true", Dizimo.class)
        .setParameter("membroId", membroId)
        .getResultList();
}


public Membro buscarPorId(Long id) {
    return em.find(Membro.class, id); // NÃO FAZ JOIN FETCH
}

public Congregacao buscarCongregacaoPorId(Long id) {
    return em.find(Congregacao.class, id); // NÃO FAZ JOIN FETCH
}

    public EntityManager getEntityManager() {
        return em;
    }

    public void setEntityManager(EntityManager entityManager) {
        this.em = entityManager;
    }

    public Class<T> getEntidade() {
        return entidade;
    }

    public void setEntidade(Class<T> entidade) {
        this.entidade = entidade;
    }
    


}
