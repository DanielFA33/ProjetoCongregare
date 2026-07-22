package com.br.congregare.multitenati;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter("/*")
public class TenantFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpSession session = req.getSession(false);

        // 1) Define o padrão como "public" (Master)
        String tenant = "public";

        // 2) Tenta recuperar o tenant da sessão do usuário
        if (session != null) {
            Object tenantSession = session.getAttribute("tenant");
            if (tenantSession != null) {
                String t = tenantSession.toString().trim();
                if (!t.isEmpty()) {
                    tenant = t;
                }
            }
        }

        // 3) Seta o contexto para esta requisição específica (ThreadLocal)
        TenantContext.setTenant(tenant);
        
        // Log para debug no console do NetBeans (ajuda muito a ver se trocou o banco)
        // System.out.println("DEBUG FILTRO: Requisição [" + req.getRequestURI() + "] usando Tenant: " + tenant);

        try {
            // Segue o fluxo normal da aplicação
            chain.doFilter(request, response);
        } finally {
            // 4) SEMPRE limpa o ThreadLocal ao final da requisição por segurança
            TenantContext.clear();
        }
    }
}
