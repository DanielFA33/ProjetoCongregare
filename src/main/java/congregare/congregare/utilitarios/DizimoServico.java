/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package congregare.congregare.utilitarios;

import com.br.congregare.cliente.ClienteIgreja;
import com.br.congregare.multitenati.TenantContext;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import membro.membro.generico.ServicoGenerico;
import pricipal.pessoa.pessoa.Dizimo;
import pricipal.pessoa.pessoa.Membro;

/**
 *
 * @author atdan
 */
@Stateless
public class DizimoServico extends ServicoGenerico<Dizimo> {

    @PersistenceContext
    private EntityManager entityManager;

    public DizimoServico() {

        super(Dizimo.class);
    }
    
  public void salvar(Dizimo d) {
        String tenant = TenantContext.getTenant();
        if (tenant == null || tenant.isBlank() || "public".equalsIgnoreCase(tenant)) {
            throw new IllegalStateException("Tenant inválido ao salvar dízimo: " + tenant);
        }

        // Garante transação
        em.joinTransaction();

        // 🔥 O pulo do gato: SET LOCAL (vale só dentro da transação)
        em.createNativeQuery("SET LOCAL search_path TO " + tenant + ", public")
          .executeUpdate();

        // DEBUG: confirma o schema do INSERT
        Object schemaAtual = em.createNativeQuery("SELECT current_schema()").getSingleResult();
        System.out.println("SCHEMA NO SALVAR DÍZIMO = " + schemaAtual);

        // Recarrega membro gerenciado (evita erro de cascade)
        Long membroId = d.getMembro().getId();
        Membro membroGerenciado = em.find(Membro.class, membroId);
        d.setMembro(membroGerenciado);

        em.persist(d);
        em.flush();
    }
  
  
public BigDecimal calcularTotalDizimos(Date data, ClienteIgreja cliente) {
    try {
        String tenant = TenantContext.getTenant();
        validarTenant(tenant);

        entityManager.joinTransaction();
        entityManager.createNativeQuery("SET LOCAL search_path TO " + tenant + ", public").executeUpdate();

        String jpql = "SELECT COALESCE(SUM(d.valor), 0) FROM Dizimo d " +
                      "WHERE CAST(d.data AS date) = CAST(:data AS date) " +
                      "AND d.fechado = false";

        return entityManager.createQuery(jpql, BigDecimal.class)
                .setParameter("data", data)
                .getSingleResult();

    } catch (Exception e) {
        e.printStackTrace();
        return BigDecimal.ZERO;
    }
}
private void validarTenant(String tenant) {
    if (tenant == null || tenant.isBlank() || "public".equalsIgnoreCase(tenant)) {
        throw new IllegalStateException("Tenant inválido para consulta de totais.");
    }
}


      public Dizimo findDizimo(Long id){

    return entityManager.find(Dizimo.class , id);
}
      
     
}
