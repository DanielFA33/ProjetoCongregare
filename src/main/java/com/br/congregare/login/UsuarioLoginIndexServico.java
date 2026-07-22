/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.br.congregare.login;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;

/**
 *
 * @author atdan
 */
@Stateless
public class UsuarioLoginIndexServico {

    @PersistenceContext
    private EntityManager em;

    public void salvar(UsuarioLoginIndex index) {
        em.merge(index);
    }

    public UsuarioLoginIndex buscarPorNomeUsuario(String nomeUsuario) {
        try {
            return em.createQuery(
                "SELECT u FROM UsuarioLoginIndex u " +
                "WHERE LOWER(u.nomeUsuario) = LOWER(:nome) AND u.ativo = true",
                UsuarioLoginIndex.class
            )
            .setParameter("nome", nomeUsuario.trim())
            .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    public boolean existeNomeUsuarioGlobal(String nomeUsuario) {
        try {
            Long total = em.createQuery(
                "SELECT COUNT(u) FROM UsuarioLoginIndex u " +
                "WHERE LOWER(u.nomeUsuario) = LOWER(:nome)",
                Long.class
            )
            .setParameter("nome", nomeUsuario.trim())
            .getSingleResult();

            return total != null && total > 0;
        } catch (Exception e) {
            return false;
        }
    }
}
