/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package congregare.congregare.utilitarios;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import membro.membro.generico.ServicoGenerico;
import aluno.congregare.pricipal.Aluno;
import java.util.Date;
import java.util.List;
import pricipal.pessoa.pessoa.Membro;
import pricipal.pessoa.pessoa.Missao;

/**
 *
 * @author atdan
 */

@Stateless
public class MissaoServico  extends ServicoGenerico<Missao> {
    
   @PersistenceContext
    private EntityManager entityManager;

    public MissaoServico () {
        super(Missao.class);
    }

    // Busca membros pelo nome (com suporte a valores parciais)
    public List<Membro> findByName(String nome) {
        return entityManager.createQuery(
                "SELECT m FROM Membro m WHERE m.nome LIKE :nome", Membro.class)
                .setParameter("nome", "%" + nome + "%")
                .getResultList();
    }

    // Busca membros ativos com CPF semelhante
    public List<Membro> findByAtivoTrue(String cpf) {
        return entityManager.createQuery(
                "SELECT m FROM Membro m WHERE m.cpf LIKE :cpf AND m.ativo = TRUE", Membro.class)
                .setParameter("cpf", "%" + cpf + "%")
                .getResultList();
    }

    // Busca membros dentro de um intervalo de datas
    public List<Membro> findByDateRange(Date dataInicio, Date dataFim) {
        return entityManager.createQuery(
                "SELECT m FROM Membro m WHERE m.dataCadastro BETWEEN :dataInicio AND :dataFim", Membro.class)
                .setParameter("dataInicio", dataInicio)
                .setParameter("dataFim", dataFim)
                .getResultList();
    }
    
    



    public List<Missao> listarTodas() {
        return entityManager.createQuery(
            "SELECT m FROM Missao m " +
            "LEFT JOIN FETCH m.membro " +
            "LEFT JOIN FETCH m.congregacao", Missao.class)
            .getResultList();
    }

    public void remover(Long id) {
        Missao missao = entityManager.find(Missao.class, id);
        if (missao != null) {
            entityManager.remove(missao);
        }
    
    }

    
}
