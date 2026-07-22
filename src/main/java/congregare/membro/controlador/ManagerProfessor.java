///*
// * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
// * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
// */
//package congregare.membro.controlador;
//
//import aluno.congregare.pricipal.Classe;
//import aluno.congregare.pricipal.Professor;
//import congregare.congregare.utilitarios.ClassesEbd;
//import congregare.congregare.utilitarios.Mensagem;
//import jakarta.annotation.PostConstruct;
//import jakarta.ejb.EJB;
//import jakarta.faces.view.ViewScoped;
//import jakarta.inject.Named;
//import java.io.Serializable;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//import membro.membro.generico.ServicoGenerico;
//
///**
// *
// * @author atdan
// */
//@Named
//@ViewScoped
//public class ManagerProfessor implements Serializable {
//
//    @EJB
//    ServicoGenerico salvarprofessor;
//
//    private Professor professor;
//    private List<Professor> professores;
//    private Classe classe;
//    private List<Classe> classes;
//    private List<ClassesEbd> ebdclasse;
//    
//    public ManagerProfessor (){
//            ebdclasse = Arrays.asList(ClassesEbd.values());
//
//        
//    }
//
//    @PostConstruct
//    public void instanciar() {
//        professor = new Professor();
//        professor.setClasse(classe);
//        professores = new ArrayList<>();
//
//    }
//
//    public void salvarProfessor() {
//
//        salvarprofessor.salvarProfessor(professor);
//        instanciar();
//        Mensagem.msg("Professor Cadastrado com sucesso");
//    }
//
//    public ServicoGenerico getSalvarprofessor() {
//        return salvarprofessor;
//    }
//
//    public void setSalvarprofessor(ServicoGenerico salvarprofessor) {
//        this.salvarprofessor = salvarprofessor;
//    }
//
//    public Professor getProfessor() {
//        return professor;
//    }
//
//    public void setProfessor(Professor professor) {
//        this.professor = professor;
//    }
//
//    public List<Professor> getProfessores() {
//        return professores;
//    }
//
//    public void setProfessores(List<Professor> professores) {
//        this.professores = professores;
//    }
//
//    public Classe getClasse() {
//        return classe;
//    }
//
//    public void setClasse(Classe classe) {
//        this.classe = classe;
//    }
//
//    public List<Classe> getClasses() {
//        return classes;
//    }
//
//    public void setClasses(List<Classe> classes) {
//        this.classes = classes;
//    }
//
//    public List<ClassesEbd> getEbdclasse() {
//        return ebdclasse;
//    }
//
//    public void setEbdclasse(List<ClassesEbd> ebdclasse) {
//        this.ebdclasse = ebdclasse;
//    }
//
//}
