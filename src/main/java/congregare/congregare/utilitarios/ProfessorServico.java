///*
// * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
// * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
// */
//package congregare.congregare.utilitarios;
//
//import aluno.congregare.pricipal.Aluno;
//import aluno.congregare.pricipal.Professor;
//import jakarta.persistence.EntityManager;
//import jakarta.persistence.PersistenceContext;
//import java.util.Date;
//import java.util.List;
//import membro.membro.generico.ServicoGenerico;
//import pricipal.pessoa.pessoa.Membro;
//
///**
// *
// * @author atdan
// */
//public class ProfessorServico extends ServicoGenerico<Professor> {
//    
//    @PersistenceContext
//    private EntityManager entityManager;
//    
//     public ProfessorServico() {
//        super(Professor.class);
//    }
//     
//      // Busca membros pelo nome (com suporte a valores parciais)
//    public List<Membro> findByName(String nome) {
//        return entityManager.createQuery(
//                "SELECT m FROM Membro m WHERE m.nome LIKE :nome", Membro.class)
//                .setParameter("nome", "%" + nome + "%")
//                .getResultList();
//    }
//
//    // Busca membros ativos com CPF semelhante
//    public List<Membro> findByAtivoTrue(String cpf) {
//        return entityManager.createQuery(
//                "SELECT m FROM Membro m WHERE m.cpf LIKE :cpf AND m.ativo = TRUE", Membro.class)
//                .setParameter("cpf", "%" + cpf + "%")
//                .getResultList();
//    }
//
//    // Busca membros dentro de um intervalo de datas
//    public List<Membro> findByDateRange(Date dataInicio, Date dataFim) {
//        return entityManager.createQuery(
//                "SELECT m FROM Membro m WHERE m.dataCadastro BETWEEN :dataInicio AND :dataFim", Membro.class)
//                .setParameter("dataInicio", dataInicio)
//                .setParameter("dataFim", dataFim)
//                .getResultList();
//    }
//
//
//    
//}
