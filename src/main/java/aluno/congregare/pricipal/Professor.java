/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aluno.congregare.pricipal;

import aluno.congregare.pricipal.Classe;
import congregare.congregare.utilitarios.ClassesEbd;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.util.Date;
import membro.membro.generico.MembroGenerico;
import pricipal.pessoa.pessoa.Endereco;

/**
 *
 * @author atdan
 */

@Entity
@Table(name = "professorres")
public class Professor extends MembroGenerico  {
    
    @Id
    @SequenceGenerator(name = "seq_professor", sequenceName = "seq_professor")
    @GeneratedValue(generator = "seq_professor", strategy = GenerationType.SEQUENCE)
    private String nome;
    private String cpf;
   
    @ManyToOne(cascade = CascadeType.PERSIST)
    private Classe classe;
    
//    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
//    private Endereco endereco;
    
    @Enumerated(EnumType.STRING)
    private ClassesEbd classeprofessor;
    

   public Professor() {
    }

    public String getNome() {
        return nome;
    }

   

    public void setNome(String nome) {
        this.nome = nome;
    }

   

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

   
    

    public Classe getClasse() {
        return classe;
    }

    public void setClasse(Classe classe) {
        this.classe = classe;
    }    

//    public Endereco getEndereco() {
//        return endereco;
//    }
//
//    public void setEndereco(Endereco endereco) {
//        this.endereco = endereco;
//    }

    public ClassesEbd getClasseprofessor() {
        return classeprofessor;
    }

    public void setClasseprofessor(ClassesEbd classeprofessor) {
        this.classeprofessor = classeprofessor;
    }
    
}
