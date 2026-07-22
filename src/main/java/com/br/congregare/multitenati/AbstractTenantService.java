/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


/**
 *
 * @author atdan
 */
   

import com.br.congregare.multitenati.TenantContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

public abstract class AbstractTenantService {

    @PersistenceContext
    protected EntityManager em;

    protected String getTenantAtual() {
        String tenant = TenantContext.getTenant();
        validarTenant(tenant);
        return tenant;
    }

    protected void validarTenant(String tenant) {
        if (tenant == null || tenant.isBlank()) {
            throw new IllegalArgumentException("Tenant inválido.");
        }

        if (!tenant.matches("[a-zA-Z0-9_]+")) {
            throw new IllegalArgumentException("Tenant inválido: caracteres não permitidos.");
        }
    }

    /**
     * Aplica o schema do tenant na conexão da transação atual.
     */
    protected void aplicarTenantNoJPA() {
        String tenant = getTenantAtual();
        em.createNativeQuery("SET LOCAL search_path TO " + tenant).executeUpdate();
    }
}
    

