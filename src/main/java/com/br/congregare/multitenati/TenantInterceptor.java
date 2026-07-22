/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.br.congregare.multitenati;



import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.sql.Connection;
import java.sql.Statement;

@Interceptor
public class TenantInterceptor {

    @PersistenceContext
    private EntityManager em;

    @AroundInvoke
    public Object aplicarTenant(InvocationContext ctx) throws Exception {
        String tenant = TenantContext.getTenant();

        Connection conn = em.unwrap(Connection.class);
        try (Statement st = conn.createStatement()) {
            st.execute("SET search_path TO " + tenant + ", public");
        }

        return ctx.proceed();
    }
}