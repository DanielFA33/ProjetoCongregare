/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.br.congregare.multitenati;

import jakarta.annotation.Resource;
import java.sql.Connection;
import java.sql.Statement;
import javax.sql.DataSource;

/**
 *
 * @author atdan
 */
public class TenantSchemaResolver {

    @Resource(lookup = "jdbc/congregare")
    private static DataSource ds;

    public static void setSchema(String schema) {
        try (Connection c = ds.getConnection();
             Statement s = c.createStatement()) {

            s.execute("SET search_path TO " + schema);

        } catch (Exception e) {
            throw new RuntimeException("Erro ao definir schema do tenant", e);
        }
    }

    public static void clear() {
        try (Connection c = ds.getConnection();
             Statement s = c.createStatement()) {

            s.execute("SET search_path TO public");

        } catch (Exception e) {
            // ignore
        }
    }
}