package congregare.congregare.utilitarios;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import membro.membro.generico.ServicoGenerico;
import pricipal.pessoa.pessoa.Funcionario;

@Stateless
public class FuncionarioServico extends ServicoGenerico<Funcionario> {

    @PersistenceContext
    private EntityManager entityManager;

    public FuncionarioServico() {
        super(Funcionario.class);
    }

    // Buscar todos os funcionários ativos
    public List<Funcionario> buscarTodos() {
        return entityManager.createQuery("SELECT f FROM Funcionario f WHERE f.ativo = true", Funcionario.class)
                .getResultList();
    }

    // Buscar funcionário por ID
    public Funcionario find(Long id) {
        return entityManager.find(Funcionario.class, id);
    }

    // Buscar por nome (com LIKE)
    public List<Funcionario> findByName(String nome) {
        return entityManager.createQuery(
                "SELECT f FROM Funcionario f WHERE LOWER(f.nome) LIKE :nome", Funcionario.class)
                .setParameter("nome", "%" + nome.toLowerCase() + "%")
                .getResultList();
    }

    // Buscar por nome ou CPF (usado para pesquisa)
    public List<Funcionario> buscarPorNomeOuCpf(String termo) {
        return entityManager.createQuery(
                "SELECT f FROM Funcionario f WHERE LOWER(f.nome) LIKE :termo OR REPLACE(REPLACE(f.cpf, '.', ''), '-', '') = :cpf",
                Funcionario.class)
                .setParameter("termo", "%" + termo.toLowerCase() + "%")
                .setParameter("cpf", termo.replaceAll("[^0-9]", "")) // remove pontos e traços
                .getResultList();
    }

    // Salvar ou atualizar funcionário
    public void salvarFuncionario(Funcionario funcionario) {
        if (funcionario.getId() == null) {
            entityManager.persist(funcionario);
        } else {
            entityManager.merge(funcionario);
        }
    }

    // Remover funcionário
    public void removerFuncionario(Funcionario funcionario) {
        Funcionario f = entityManager.find(Funcionario.class, funcionario.getId());
        if (f != null) {
            entityManager.remove(f);
        }
    }
}
