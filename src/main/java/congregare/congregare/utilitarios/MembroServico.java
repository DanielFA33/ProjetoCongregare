package congregare.congregare.utilitarios;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Date;
import java.util.List;
import membro.membro.generico.ServicoGenerico;
import aluno.congregare.pricipal.Aluno;
import com.br.congregare.cliente.ClienteIgreja;
import com.br.congregare.multitenati.TenantContext;
import jakarta.persistence.TypedQuery;
import java.util.ArrayList;
import pricipal.pessoa.pessoa.Congregacao;
import pricipal.pessoa.pessoa.Dizimo;
import pricipal.pessoa.pessoa.Membro;

@Stateless
public class MembroServico extends ServicoGenerico<Membro> {

    @PersistenceContext
    private EntityManager entityManager;

    public MembroServico() {
        super(Membro.class);
    }
    
    
public Long contarMembrosPorCongregacao(Congregacao congregacao) {
    try {
        aplicarTenantNoJPA();

        if (congregacao == null || congregacao.getId() == null) {
            return 0L;
        }

        Long total = entityManager.createQuery(
            "SELECT COUNT(m) FROM Membro m " +
            "WHERE m.congregacao.id = :id AND m.ativo = true",
            Long.class
        )
        .setParameter("id", congregacao.getId())
        .getSingleResult();

        System.out.println("Congregação: " + congregacao.getNome()
                + " | ID: " + congregacao.getId()
                + " | Total membros: " + total);

        return total != null ? total : 0L;

    } catch (Exception e) {
        e.printStackTrace();
        return 0L;
    }
}

public Long contarTotalMembros() {
    try {
        aplicarTenantNoJPA();

        Long total = entityManager.createQuery(
            "SELECT COUNT(m) FROM Membro m WHERE m.ativo = true",
            Long.class
        ).getSingleResult();

        return total != null ? total : 0L;

    } catch (Exception e) {
        e.printStackTrace();
        return 0L;
    }
}


    // Busca membros ativos com CPF semelhante
    public List<Membro> findByAtivoTrue(String cpf) {
        aplicarTenantNoJPA();
        return entityManager.createQuery(
                "SELECT m FROM Membro m WHERE m.cpf LIKE :cpf AND m.ativo = TRUE", Membro.class)
                .setParameter("cpf", "%" + cpf + "%")
                .getResultList();
    }

    public boolean existeCpfOuNome(String cpf, String nome) {
        aplicarTenantNoJPA();
        String jpql = "SELECT COUNT(m) FROM Membro m WHERE m.cpf = :cpf OR LOWER(m.nome) = :nome";
        Long count = entityManager.createQuery(jpql, Long.class)
                .setParameter("cpf", cpf)
                .setParameter("nome", nome.toLowerCase())
                .getSingleResult();
        return count > 0;
    }

    public List<Membro> findMembrosComSomaDizimosPorNomeOuCpf(String nomeOuCpf) {
        aplicarTenantNoJPA();
        return entityManager.createQuery(
                "SELECT m FROM Membro m LEFT JOIN FETCH m.dizimos WHERE m.nome LIKE :nomeOuCpf OR m.cpf LIKE :nomeOuCpf",
                Membro.class
        )
                .setParameter("nomeOuCpf", "%" + nomeOuCpf + "%")
                .getResultList();
    }

    public List<Membro> buscarPorNomeOuCpfECliente(String termo, ClienteIgreja cliente) {
        aplicarTenantNoJPA();

        return em.createQuery(
                "SELECT m FROM Membro m "
                + "WHERE m.cliente = :cliente "
                + "AND m.ativo = true "
                + "AND (LOWER(m.nome) LIKE :termo OR m.cpf = :cpf)",
                Membro.class)
                .setParameter("cliente", cliente)
                .setParameter("termo", "%" + termo.toLowerCase() + "%")
                .setParameter("cpf", termo)
                .getResultList();
    }

    private void aplicarTenantNoJPA() {
        String tenant = TenantContext.getTenant();
        validarTenant(tenant);

        em.joinTransaction();
        em.createNativeQuery("SET LOCAL search_path TO " + tenant + ", public").executeUpdate();
    }

    private void validarTenant(String tenant) {
        if (tenant == null || tenant.isBlank() || "public".equalsIgnoreCase(tenant)) {
            throw new IllegalStateException("Tenant inválido para a operação: " + tenant);
        }

        if (!tenant.matches("[a-zA-Z0-9_]+")) {
            throw new IllegalStateException("Tenant inválido: caracteres não permitidos.");
        }
    }


    public List<Membro> buscarInativosPorCliente(ClienteIgreja cliente) {
        aplicarTenantNoJPA();
        return em.createQuery(
                "SELECT m FROM Membro m WHERE m.cliente = :cliente AND m.ativo = false",
                Membro.class)
                .setParameter("cliente", cliente)
                .getResultList();
    }

    public void reativarMembro(Membro membro) {
        aplicarTenantNoJPA();
        membro.setAtivo(true);
        entityManager.merge(membro);
    }

    // Busca membros dentro de um intervalo de datas
    public List<Membro> findByDateRange(Date dataInicio, Date dataFim) {
        aplicarTenantNoJPA();
        return entityManager.createQuery(
                "SELECT m FROM Membro m WHERE m.dataCadastro BETWEEN :dataInicio AND :dataFim", Membro.class)
                .setParameter("dataInicio", dataInicio)
                .setParameter("dataFim", dataFim)
                .getResultList();
    }
    
    public Membro buscarPorId(Long id) {

    System.out.println("TENANT = " + TenantContext.getTenant());

    aplicarTenantNoJPA();

    return em.find(Membro.class, id);
}

//    public Membro buscarPorId(Long id) {
//        aplicarTenantNoJPA();
//        return entityManager.find(Membro.class, id);
//    }

    public List<Membro> buscarPorNomeOuCpf(String termo) {
        aplicarTenantNoJPA();
        String jpql = "SELECT m FROM Membro m WHERE LOWER(m.nome) LIKE :termo OR m.cpf = :cpf";
        return entityManager.createQuery(jpql, Membro.class)
                .setParameter("termo", "%" + termo.toLowerCase() + "%")
                .setParameter("cpf", termo)
                .getResultList();
    }

    public List<Membro> buscarPorCliente(ClienteIgreja cliente) {
        aplicarTenantNoJPA();
        return em.createQuery(
                "SELECT m FROM Membro m WHERE m.cliente = :cliente AND m.ativo = true",
                Membro.class)
                .setParameter("cliente", cliente)
                .getResultList();
    }

    public List<Dizimo> buscarDizimosPorMembroECliente(Long membroId, ClienteIgreja cliente) {
        aplicarTenantNoJPA();
        return em.createQuery(
                "SELECT d FROM Dizimo d "
                + "WHERE d.membro.id = :membroId "
                + "AND d.membro.cliente = :cliente",
                Dizimo.class)
                .setParameter("membroId", membroId)
                .setParameter("cliente", cliente)
                .getResultList();
    }

    public List<Membro> buscarMembrosInativosPorCliente(ClienteIgreja cliente) {
        aplicarTenantNoJPA();
        return em.createQuery(
                "SELECT m FROM Membro m "
                + "WHERE m.ativo = false "
                + "AND m.cliente = :cliente",
                Membro.class)
                .setParameter("cliente", cliente)
                .getResultList();
    }

    public List<Membro> buscarPorNomeECpf(String termo) {
        aplicarTenantNoJPA();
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
            query = entityManager.createQuery(jpql, Membro.class);
            query.setParameter("cpf", termoLimpo);
        } else {
            jpql = "SELECT m FROM Membro m WHERE LOWER(m.nome) LIKE :termo AND m.ativo = true";
            query = entityManager.createQuery(jpql, Membro.class);
            query.setParameter("termo", "%" + termo.toLowerCase() + "%");
        }

        return query.getResultList();
    }

    public Membro find(Long id) {
        aplicarTenantNoJPA();
        return entityManager.find(Membro.class, id);
    }

    public Dizimo findDizimo(Long id) {
        aplicarTenantNoJPA();
        return entityManager.find(Dizimo.class, id);
    }
}
