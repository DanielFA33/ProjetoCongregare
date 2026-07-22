/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.br.congregare.pagamento.stripe;

/**
 *
 * @author atdan
 */

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import java.util.Date;

@Stateless
public class CadastroPendenteAssinaturaServico {

    @PersistenceContext
    private EntityManager em;

    public CadastroPendenteAssinatura salvar(CadastroPendenteAssinatura cadastro) {
        if (cadastro.getDataCriacao() == null) {
            cadastro.setDataCriacao(new Date());
        }
        cadastro.setDataAtualizacao(new Date());
        em.persist(cadastro);
        return cadastro;
    }

    public CadastroPendenteAssinatura atualizar(CadastroPendenteAssinatura cadastro) {
        cadastro.setDataAtualizacao(new Date());
        return em.merge(cadastro);
    }

    public CadastroPendenteAssinatura buscarPorCheckoutRef(String checkoutRef) {
        try {
            return em.createQuery(
                    "SELECT c FROM CadastroPendenteAssinatura c WHERE c.checkoutRef = :ref",
                    CadastroPendenteAssinatura.class
            )
            .setParameter("ref", checkoutRef)
            .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    public void flush() {
        em.flush();
    }
}