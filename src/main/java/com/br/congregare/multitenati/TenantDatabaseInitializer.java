package com.br.congregare.multitenati;

import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;

import javax.sql.DataSource;
import java.sql.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Stateless
public class TenantDatabaseInitializer {

    private static final String TEMPLATE_SCHEMA = "public";

    @Resource(lookup = "jdbc/congregare")
    private DataSource ds;
    
    

    private static final List<String> TABELAS = Arrays.asList(
            "congregacao",
            "membro_dados",
            "saida",
            "dizimos",
            "endereco",
            "missao",
            "ofertas",
            "permissao",
            "usuario",
            "usuario_permissao"
    );

@jakarta.ejb.TransactionAttribute(jakarta.ejb.TransactionAttributeType.REQUIRES_NEW)
public void criarEstruturaTenant(String schema) {
    validarSchema(schema);

    try (Connection conn = ds.getConnection();
         Statement st = conn.createStatement()) {

        // 1) cria schema
        st.execute("CREATE SCHEMA IF NOT EXISTS " + schema);

        // 2) cria tabelas clonando do template
        for (String tabela : TABELAS) {
            if (!existeTabela(conn, schema, tabela)) {
                st.execute(
                    "CREATE TABLE " + schema + "." + tabela
                    + " (LIKE " + TEMPLATE_SCHEMA + "." + tabela
                    + " INCLUDING DEFAULTS INCLUDING INDEXES)"
                );
            }
        }

        criarSequencesDeDefaults(conn, schema);
        corrigirDefaultsDeSequence(conn, TEMPLATE_SCHEMA, schema);
        criarSequenceUsuario(conn, schema);
        sincronizarSequencesComDados(conn, schema);
        criarForeignKeys(conn, schema);

        // CRIA AS PERMISSÕES PADRÃO
        inserirDadosMestres(conn, schema);

    } catch (SQLException e) {
        throw new RuntimeException("Erro ao criar estrutura do tenant: " + schema, e);
    }
}

   // Método que popula as tabelas essenciais do novo schema
 private void inserirDadosMestres(Connection conn, String schema) throws SQLException {

    try (Statement st = conn.createStatement()) {

        st.execute(
            "INSERT INTO " + schema + ".permissao(nome) " +
            "SELECT 'ADMINISTRADOR' " +
            "WHERE NOT EXISTS (" +
            "SELECT 1 FROM " + schema + ".permissao " +
            "WHERE nome = 'ADMINISTRADOR')"
        );

        st.execute(
            "INSERT INTO " + schema + ".permissao(nome) " +
            "SELECT 'USUARIO' " +
            "WHERE NOT EXISTS (" +
            "SELECT 1 FROM " + schema + ".permissao " +
            "WHERE nome = 'USUARIO')"
        );
    }
}
    
    private void criarSequenceUsuario(Connection conn, String schema) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE SEQUENCE IF NOT EXISTS " + schema + ".seq_usuario START WITH 1 INCREMENT BY 1");
            st.execute(
                    "ALTER TABLE " + schema + ".usuario "
                    + "ALTER COLUMN id SET DEFAULT nextval('" + schema + ".seq_usuario'::regclass)"
            );
            st.execute(
                    "SELECT setval('" + schema + ".seq_usuario', "
                    + "COALESCE((SELECT MAX(id) FROM " + schema + ".usuario), 0) + 1, false)"
            );
        }
    }

    private void criarForeignKeys(Connection conn, String schema) throws SQLException {
        if (!existeConstraint(conn, schema, "endereco", "fk_endereco_membro_id")) {
            try (Statement st = conn.createStatement()) {
                st.execute(
                        "ALTER TABLE " + schema + ".endereco "
                        + "ADD CONSTRAINT fk_endereco_membro_id "
                        + "FOREIGN KEY (membro_id) REFERENCES " + schema + ".membro_dados(id)"
                );
            }
        }
    }

    private void sincronizarSequencesComDados(Connection conn, String schema) throws SQLException {
        String sql
                = "SELECT table_name, column_name, column_default "
                + "FROM information_schema.columns "
                + "WHERE table_schema = ? "
                + "AND column_default LIKE 'nextval(%'";

        Pattern p = Pattern.compile("nextval\\('([^']+)'::regclass\\)");

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, schema);

            try (ResultSet rs = ps.executeQuery(); Statement st = conn.createStatement()) {

                while (rs.next()) {
                    String table = rs.getString("table_name");
                    String column = rs.getString("column_name");
                    String def = rs.getString("column_default");

                    if (def == null) {
                        continue;
                    }

                    Matcher m = p.matcher(def);
                    if (!m.find()) {
                        continue;
                    }

                    String seqRef = m.group(1); // ex: tenant_1.usuario_id_seq
                    String seqName;

                    if (seqRef.contains(".")) {
                        String[] parts = seqRef.split("\\.", 2);
                        seqName = parts[1];
                    } else {
                        seqName = seqRef;
                    }

                    String sqlSetval
                            = "SELECT setval('" + schema + "." + seqName + "', "
                            + "COALESCE((SELECT MAX(" + column + ") FROM " + schema + "." + table + "), 0) + 1, false)";

                    st.execute(sqlSetval);
                }
            }
        }
    }

    private boolean existeConstraint(Connection conn, String schema, String tabela, String constraintName) throws SQLException {
        String sql
                = "SELECT 1 "
                + "FROM information_schema.table_constraints "
                + "WHERE table_schema = ? "
                + "AND table_name = ? "
                + "AND constraint_name = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, schema);
            ps.setString(2, tabela);
            ps.setString(3, constraintName);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ========= helpers =========
    private void validarSchema(String schema) {
        if (schema == null || schema.isBlank()) {
            throw new IllegalArgumentException("Schema inválido");
        }
        if (!schema.matches("[a-zA-Z0-9_]+")) {
            throw new IllegalArgumentException("Schema inválido (caracteres não permitidos)");
        }
    }

    private boolean existeTabela(Connection conn, String schema, String tabela) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM information_schema.tables WHERE table_schema=? AND table_name=?"
        )) {
            ps.setString(1, schema);
            ps.setString(2, tabela);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean existeSequence(Connection conn, String schema, String seq) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM information_schema.sequences WHERE sequence_schema=? AND sequence_name=?"
        )) {
            ps.setString(1, schema);
            ps.setString(2, seq);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Cria automaticamente sequences usadas em DEFAULT nextval(...) Ex:
     * nextval('tenant_6.usuario_id_seq'::regclass) -> cria usuario_id_seq no
     * tenant_6
     */
    private void criarSequencesDeDefaults(Connection conn, String schemaNovo) throws SQLException {
        // pega colunas com default nextval(...)
        String sql
                = "SELECT table_name, column_name, column_default "
                + "FROM information_schema.columns "
                + "WHERE table_schema = ? AND column_default LIKE 'nextval(%'";

        Pattern p = Pattern.compile("nextval\\('([^']+)'::regclass\\)");

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, schemaNovo);

            try (ResultSet rs = ps.executeQuery(); Statement st = conn.createStatement()) {

                while (rs.next()) {
                    String def = rs.getString("column_default");
                    if (def == null) {
                        continue;
                    }

                    Matcher m = p.matcher(def);
                    if (!m.find()) {
                        continue;
                    }

                    String seqRef = m.group(1); // ex: tenant_6.usuario_id_seq OU usuario_id_seq
                    String seqName;
                    String seqSchema;

                    if (seqRef.contains(".")) {
                        String[] parts = seqRef.split("\\.", 2);
                        seqSchema = parts[0];
                        seqName = parts[1];
                    } else {
                        seqSchema = schemaNovo;
                        seqName = seqRef;
                    }

                    // a sequence precisa existir no schemaNovo
                    if (!existeSequence(conn, schemaNovo, seqName)) {
                        st.execute("CREATE SEQUENCE " + schemaNovo + "." + seqName + " INCREMENT BY 1 START WITH 1");
                    }

                    // garante que o default aponta para o schemaNovo
                    String novoDefault = "nextval('" + schemaNovo + "." + seqName + "'::regclass)";
                    String table = rs.getString("table_name");
                    String col = rs.getString("column_name");

                    st.execute(
                            "ALTER TABLE " + schemaNovo + "." + table
                            + " ALTER COLUMN " + col + " SET DEFAULT " + novoDefault
                    );
                }
            }
        }
    }

    /**
     * Corrige defaults copiadas do template:
     * nextval('tenant_1.seq_dizimo'::regclass) ->
     * nextval('tenant_6.seq_dizimo'::regclass)
     */
    private void corrigirDefaultsDeSequence(Connection conn, String templateSchema, String novoSchema) throws SQLException {
        String sql
                = "SELECT table_name, column_name, column_default "
                + "FROM information_schema.columns "
                + "WHERE table_schema = ? AND column_default LIKE ?";

        try (PreparedStatement ps = conn.prepareStatement(sql); Statement st = conn.createStatement()) {

            ps.setString(1, novoSchema);
            ps.setString(2, "%'" + templateSchema + ".%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String table = rs.getString("table_name");
                    String col = rs.getString("column_name");
                    String def = rs.getString("column_default");

                    if (def == null) {
                        continue;
                    }

                    String novoDefault = def.replace("'" + templateSchema + ".", "'" + novoSchema + ".");
                    st.execute(
                            "ALTER TABLE " + novoSchema + "." + table
                            + " ALTER COLUMN " + col + " SET DEFAULT " + novoDefault
                    );
                }
            }
        }
    }
}
