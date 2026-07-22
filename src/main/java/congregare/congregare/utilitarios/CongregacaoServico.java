/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package congregare.congregare.utilitarios;

import com.br.congregare.cliente.ClienteIgreja;
import com.br.congregare.multitenati.TenantContext;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import membro.membro.generico.ServicoGenerico;
import pricipal.pessoa.pessoa.Congregacao;
import pricipal.pessoa.pessoa.FechamentoDiario;
import pricipal.pessoa.pessoa.Membro;
import pricipal.pessoa.pessoa.Missao;
import pricipal.pessoa.pessoa.Ofertas;
import pricipal.pessoa.pessoa.Saida;

/**
 *
 * @author atdan
 */
@Stateless
public class CongregacaoServico extends ServicoGenerico<Congregacao> {

    @PersistenceContext(unitName = "my_persistence_unit")
    private EntityManager em;

    public CongregacaoServico() {
        super(Congregacao.class);
    }

    public EntityManager getEm() {
        return this.em;
    }

    private void validarTenant(String tenant) {
        if (tenant == null || tenant.isBlank() || "public".equalsIgnoreCase(tenant)) {
            throw new IllegalStateException("Tenant inválido para a operação: " + tenant);
        }

        if (!tenant.matches("[a-zA-Z0-9_]+")) {
            throw new IllegalStateException("Tenant inválido: caracteres não permitidos.");
        }
    }

    private void aplicarTenantNoJPA() {
        String tenant = TenantContext.getTenant();
        validarTenant(tenant);

        em.joinTransaction();
        em.createNativeQuery("SET LOCAL search_path TO " + tenant + ", public").executeUpdate();
    }

    public List<Congregacao> buscarTodos() {
        return em.createQuery("SELECT c FROM Congregacao c", Congregacao.class).getResultList();
    }

    public void salvar(Congregacao congregacao) {
        em.merge(congregacao);
    }

    public List<Congregacao> buscarPorCongregacao(String nomeCongregacao) {
        return em.createQuery(
                "SELECT m FROM Congregacao m WHERE m.nome = :nome", Congregacao.class)
                .setParameter("nome", nomeCongregacao)
                .getResultList();
    }

    public void salvarMissao(Missao m) {
        String tenant = TenantContext.getTenant();
        if (tenant == null || tenant.isBlank() || "public".equalsIgnoreCase(tenant)) {
            throw new IllegalStateException("Tenant inválido ao salvar dízimo: " + tenant);
        }
        aplicarTenantNoJPA();
        // Garante transação
        em.joinTransaction();

        // 🔥 O pulo do gato: SET LOCAL (vale só dentro da transação)
        em.createNativeQuery("SET LOCAL search_path TO " + tenant + ", public")
                .executeUpdate();

        // DEBUG: confirma o schema do INSERT
        Object schemaAtual = em.createNativeQuery("SELECT current_schema()").getSingleResult();
        System.out.println("SCHEMA NO SALVAR DÍZIMO = " + schemaAtual);

        if (m.getMembro() != null && m.getMembro().getId() != null) {
            m.setMembro(em.find(Membro.class, m.getMembro().getId()));
        }
        if (m.getCongregacao() != null && m.getCongregacao().getId() != null) {
            m.setCongregacao(em.find(Congregacao.class, m.getCongregacao().getId()));
        }

        // Recarrega membro gerenciado (evita erro de cascade)
        Long membroId = m.getMembro().getId();
        Membro membroGerenciado = em.find(Membro.class, membroId);
        m.setMembro(membroGerenciado);

        em.persist(m);
        em.flush();
    }

    public void salvarSaida(Saida saida) {
        // 1. Pega o tenant do contexto
        String tenant = TenantContext.getTenant();
        validarTenant(tenant); // Validação de segurança

        // 2. Seta o tenant no objeto (ajuste o nome do método se for diferente)
        saida.setTenantId(tenant);

        aplicarTenantNoJPA();

        if (saida.getCongregacao() != null && saida.getCongregacao().getId() != null) {
            Congregacao congGerenciada = em.find(Congregacao.class, saida.getCongregacao().getId());
            saida.setCongregacao(congGerenciada);
        }

        em.persist(saida);
        em.flush();
    }

    public void salvarFechamento(FechamentoDiario fechamento) {
        // 1. Pega o tenant do contexto
        String tenant = TenantContext.getTenant();
        validarTenant(tenant);

        // 2. Seta o tenant no objeto
        fechamento.setTenantId(tenant);

        aplicarTenantNoJPA();
        em.persist(fechamento);
        em.flush();
    }

// Método auxiliar para evitar repetição de código
    public List<Congregacao> findByName(String nome) {
        return em.createQuery(
                "SELECT m FROM Congregacao m WHERE LOWER(m.nome) LIKE LOWER(:nome)", Congregacao.class)
                .setParameter("nome", "%" + nome + "%")
                .getResultList();
    }
    
 public Congregacao buscarPorIdECliente(Long id, ClienteIgreja cliente) {
    try {
        return em.createQuery(
                "SELECT c FROM Congregacao c WHERE c.id = :id AND c.tenantId = :tenant",
                Congregacao.class)
                .setParameter("id", id)
                .setParameter("tenant", cliente.getSchemaNome())
                .getSingleResult();
    } catch (NoResultException e) {
        return null;
    }
}

    public double getTotalDizimos(ClienteIgreja cliente) {
        try {
            aplicarTenantNoJPA();
            BigDecimal resultado = em.createQuery(
                    "SELECT COALESCE(SUM(d.valor), 0) FROM Dizimo d", BigDecimal.class)
                    .getSingleResult();
            return resultado.doubleValue();
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
    }

//    private double getTotal(String jpql) {
//        try {
//            aplicarTenantNoJPA();
//            Object resultado = em.createQuery(jpql).getSingleResult();
//
//            if (resultado instanceof BigDecimal) {
//                return ((BigDecimal) resultado).doubleValue();
//            } else if (resultado instanceof Double) {
//                return (Double) resultado;
//            } else if (resultado != null) {
//                return Double.parseDouble(resultado.toString());
//            } else {
//                return 0.0;
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//            return 0.0;
//        }
//    }

    
    private double getTotal(String jpql) {
    try {
        aplicarTenantNoJPA();
        // Mudança aqui: Adicionado o BigDecimal.class para garantir precisão decimal
        BigDecimal resultado = em.createQuery(jpql, BigDecimal.class).getSingleResult();

        return resultado != null ? resultado.doubleValue() : 0.0;
    } catch (Exception e) {
        e.printStackTrace();
        return 0.0;
    }
}

    
    public double getTotalOfertas(ClienteIgreja cliente) {
        aplicarTenantNoJPA();
        return getTotal("SELECT COALESCE(SUM(o.valor), 0) FROM Ofertas o");
    }

    public double getTotalMissoes(ClienteIgreja cliente) {
        aplicarTenantNoJPA();
//        return getTotal("SELECT COALESCE(SUM(m.valor), 0) FROM Missao m");
        return getTotal("SELECT COALESCE(SUM(m.valor), 0) FROM Missao m WHERE CAST(m.data AS date) = CURRENT_DATE");
    }

   
    
    public BigDecimal calcularTotalMissoess(Date data, ClienteIgreja cliente) {
        try {
            aplicarTenantNoJPA(); // Define o esquema do cliente no banco

            // Query que garante a soma de HOJE ignorando a hora
            String jpql = "SELECT COALESCE(SUM(m.valor), 0) FROM Missao m "
                    + "WHERE CAST(m.data AS date) = CAST(:data AS date)";

            return em.createQuery(jpql, BigDecimal.class)
                    .setParameter("data", data)
                    .getSingleResult();
        } catch (Exception e) {
            e.printStackTrace();
            return BigDecimal.ZERO;
        }
    }

    public double getTotalSaidas(ClienteIgreja cliente) {
        try {
            aplicarTenantNoJPA();
            BigDecimal resultado = em.createQuery(
                    "SELECT COALESCE(SUM(s.valor), 0) FROM Saida s WHERE s.data = CURRENT_DATE", BigDecimal.class)
                    .getSingleResult();
            return resultado.doubleValue();
        } catch (Exception e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    public void fecharSomenteSaidasEMissoes(Date data, ClienteIgreja cliente) {
        LocalDate localDate = data.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        Date inicio = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date fim = Date.from(localDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

        em.createQuery("UPDATE Saida s SET s.fechado = true WHERE s.data >= :inicio AND s.data < :fim")
                .setParameter("inicio", inicio)
                .setParameter("fim", fim)
                .executeUpdate();

        em.createQuery("UPDATE Missao m SET m.fechado = true WHERE m.data >= :inicio AND m.data < :fim")
                .setParameter("inicio", inicio)
                .setParameter("fim", fim)
                .executeUpdate();
    }

    public Missao buscarMissaoPorId(Long id) {
        if (id == null) {
            return null;
        }
        return em.find(Missao.class, id);
    }

    
    
    
    public List<Congregacao> buscarPorCliente(ClienteIgreja cliente) {
        if (cliente == null) {
            return new ArrayList<>(); // retorna lista vazia se cliente não definido
        }

        try {
            return em.createQuery(
                    "SELECT c FROM Congregacao c WHERE c.cliente = :cliente ORDER BY c.nome",
                    Congregacao.class)
                    .setParameter("cliente", cliente)
                    .getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public void gerarFechamentoDiario() {
        // Para cada congregação, salva um fechamento
        List<Congregacao> congregacoes = em.createQuery("SELECT c FROM Congregacao c", Congregacao.class).getResultList();
        for (Congregacao c : congregacoes) {
            BigDecimal totalSaidas = em.createQuery(
                    "SELECT COALESCE(SUM(s.valor), 0) FROM Saida s WHERE s.congregacao = :congregacao AND s.data = CURRENT_DATE", BigDecimal.class)
                    .setParameter("congregacao", c)
                    .getSingleResult();

            FechamentoDiario fechamento = new FechamentoDiario();

            fechamento.setDataFechamento(new Date());
            fechamento.setTotalSaidas(totalSaidas);

            em.persist(fechamento);
        }
    }

    public Congregacao buscarPorNome(String nome) {
        return em.createQuery("SELECT c FROM Congregacao c WHERE c.nome = :nome", Congregacao.class)
                .setParameter("nome", nome)
                .getSingleResult();
    }

    public boolean existePorNome(String nome) {

        Long count = em.createQuery(
                "SELECT COUNT(c) "
                + "FROM Congregacao c "
                + "WHERE LOWER(c.cliente.nomeIgreja) = :nome "
                + "AND c.ativo = true",
                Long.class
        )
                .setParameter("nome", nome.toLowerCase())
                .getSingleResult();

        return count > 0;
    }

    public Long contarMembrosPorCongregacao(Congregacao congregacao) {
    try {
        aplicarTenantNoJPA(); // se seu serviço de membro usa tenant
        return em.createQuery(
            "SELECT COUNT(m) FROM Membro m WHERE m.congregacao = :congregacao",
            Long.class
        )
        .setParameter("congregacao", congregacao)
        .getSingleResult();
    } catch (Exception e) {
        e.printStackTrace();
        return 0L;
    }
}
    
    public Long contarTotalMembros() {
    try {
        aplicarTenantNoJPA(); // se necessário no seu projeto
        return em.createQuery(
            "SELECT COUNT(m) FROM Membro m",
            Long.class
        )
        .getSingleResult();
    } catch (Exception e) {
        e.printStackTrace();
        return 0L;
    }
}
    
    public List<Congregacao> buscarInativas() {
        return em.createQuery("SELECT c FROM Congregacao c WHERE c.ativo = false", Congregacao.class)
                .getResultList();
    }

    public List<Congregacao> buscarTodas() {
        return em.createQuery("SELECT c FROM Congregacao c", Congregacao.class).getResultList();
    }

    public List<Congregacao> listarTodas() {
        return em.createQuery("SELECT c FROM Congregacao c ORDER BY c.nome", Congregacao.class)
                .getResultList();
    }

    public List<Saida> buscarSaidasPorCongregacaoEData(Long idCongregacao, LocalDate data, ClienteIgreja cliente) {
        return em.createQuery("SELECT s FROM Saida s WHERE s.congregacao.id = :id AND DATE(s.dataSaida) = :data", Saida.class)
                .setParameter("id", idCongregacao)
                .setParameter("data", data)
                .getResultList();
    }

    public BigDecimal calcularTotalSaidas(Long congregacaoId, Date data) {
        try {
            return em.createQuery(
                    "SELECT COALESCE(SUM(s.valor),0) FROM Saida s WHERE s.congregacao.id = :id AND s.data = :data",
                    BigDecimal.class)
                    .setParameter("id", congregacaoId)
                    .setParameter("data", data)
                    .getSingleResult();
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    public List<Membro> buscarPorNomeECpf(String termo) {
        if (termo == null || termo.trim().isEmpty()) {
            return new ArrayList<>();
        }

        termo = termo.trim();
        String termoLimpo = termo.replaceAll("[^0-9]", "");
        boolean isCpf = termoLimpo.length() == 11;

        String jpql;
        TypedQuery<Membro> query;

        if (isCpf) {
            jpql = "SELECT m FROM Membro m WHERE FUNCTION('translate', m.cpf, '.- ', '') = :cpf AND m.ativo = true";
            query = em.createQuery(jpql, Membro.class);
            query.setParameter("cpf", termoLimpo);
        } else {
            jpql = "SELECT m FROM Membro m WHERE LOWER(m.nome) LIKE :termo AND m.ativo = true";
            query = em.createQuery(jpql, Membro.class);
            query.setParameter("termo", "%" + termo.toLowerCase() + "%");
        }

        return query.getResultList();
    }

    // Se quiser também por intervalo:
    public List<Saida> buscarSaidasPorPeriodo(Date inicio, Date fim, ClienteIgreja cliente) {
        return em.createQuery(
                "SELECT s FROM Saida s WHERE s.data BETWEEN :inicio AND :fim", Saida.class)
                .setParameter("inicio", inicio)
                .setParameter("fim", fim)
                .getResultList();
    }

    public List<Saida> buscarSaidasPorData(Date data, ClienteIgreja cliente) {
        Calendar inicio = Calendar.getInstance();
        inicio.setTime(data);
        inicio.set(Calendar.HOUR_OF_DAY, 0);
        inicio.set(Calendar.MINUTE, 0);
        inicio.set(Calendar.SECOND, 0);
        inicio.set(Calendar.MILLISECOND, 0);

        Calendar fim = Calendar.getInstance();
        fim.setTime(data);
        fim.set(Calendar.HOUR_OF_DAY, 23);
        fim.set(Calendar.MINUTE, 59);
        fim.set(Calendar.SECOND, 59);
        fim.set(Calendar.MILLISECOND, 999);

        return em.createQuery("SELECT s FROM Saida s WHERE s.data BETWEEN :inicio AND :fim", Saida.class)
                .setParameter("inicio", inicio.getTime())
                .setParameter("fim", fim.getTime())
                .getResultList();
    }

    private BigDecimal soma(String entidade, Date data) {

        LocalDate localDate = data.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        Date inicio = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date fim = Date.from(localDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

        TypedQuery<Number> query = em.createQuery(
                "SELECT COALESCE(SUM(e.valor),0) "
                + "FROM " + entidade + " e "
                + "WHERE e.data >= :inicio AND e.data < :fim AND e.fechado = false",
                Number.class
        );

        query.setParameter("inicio", inicio);
        query.setParameter("fim", fim);

        Number result = query.getSingleResult();
        return result != null ? BigDecimal.valueOf(result.doubleValue()) : BigDecimal.ZERO;
    }

    public BigDecimal calcularTotalDizimos(Date data, ClienteIgreja cliente) {
        return soma("Dizimo", data);
    }

    public BigDecimal calcularTotalOfertas(Date data, ClienteIgreja cliente) {
        return soma("Ofertas", data);
    }

    public BigDecimal calcularTotalMissoes(Date data, ClienteIgreja cliente) {
        return soma("Missao", data);
    }
    public BigDecimal calcularTotalSaidas(Date data, ClienteIgreja cliente) {
        return soma("Saida", data);
    }

    public void fecharMovimentacoesDoDia(Date data, ClienteIgreja cliente) {
    aplicarTenantNoJPA();

    LocalDate localDate = data.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    Date inicio = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    Date fim = Date.from(localDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

    em.createQuery("UPDATE Missao m SET m.fechado = true WHERE m.data >= :inicio AND m.data < :fim")
            .setParameter("inicio", inicio)
            .setParameter("fim", fim)
            .executeUpdate();

    em.createQuery("UPDATE Saida s SET s.fechado = true WHERE s.data >= :inicio AND s.data < :fim")
            .setParameter("inicio", inicio)
            .setParameter("fim", fim)
            .executeUpdate();

    em.flush();
}

    public void fecharDizimosOfertas(Date data, ClienteIgreja cliente) {
    aplicarTenantNoJPA();

    LocalDate localDate = data.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    Date inicio = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    Date fim = Date.from(localDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

    em.createQuery("UPDATE Dizimo d SET d.fechado = true WHERE d.data >= :inicio AND d.data < :fim")
            .setParameter("inicio", inicio)
            .setParameter("fim", fim)
            .executeUpdate();

    em.createQuery("UPDATE Ofertas o SET o.fechado = true WHERE o.data >= :inicio AND o.data < :fim")
            .setParameter("inicio", inicio)
            .setParameter("fim", fim)
            .executeUpdate();

    em.flush();
}

//    public void fecharDizimosOfertas(Date data, ClienteIgreja cliente) {
//        aplicarTenantNoJPA();
//
//        LocalDate localDate = data.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
//        Date inicio = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
//        Date fim = Date.from(localDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
//
//        em.createQuery("UPDATE Dizimo d SET d.fechado = true WHERE d.data >= :inicio AND d.data < :fim")
//                .setParameter("inicio", inicio)
//                .setParameter("fim", fim)
//                .executeUpdate();
//
//        em.createQuery("UPDATE Ofertas o SET o.fechado = true WHERE o.data >= :inicio AND o.data < :fim")
//                .setParameter("inicio", inicio)
//                .setParameter("fim", fim)
//                .executeUpdate();
//    }

    public Congregacao find(Long id) {

        return em.find(Congregacao.class, id);
    }

}
