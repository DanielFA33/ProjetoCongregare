/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.br.congregare.multitenati;

/**
 *
 * @author atdan
 */


import com.br.congregare.cliente.ClienteIgreja;
import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;
import pricipal.pessoa.pessoa.Permissao;

@Stateless
public class TenantService {

    @Resource(lookup = "jdbc/congregare")
    private DataSource ds;

    public void criarSchema(String schema) {
        try (Connection c = ds.getConnection();
             Statement s = c.createStatement()) {

            s.execute("CREATE SCHEMA IF NOT EXISTS " + schema);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}




