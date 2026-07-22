/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package congregare.membro.controlador;

import congregare.congregare.utilitarios.Estado;
import congregare.congregare.utilitarios.Funcao;
import congregare.congregare.utilitarios.FuncionarioServico;
import congregare.congregare.utilitarios.Mensagem;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import pricipal.pessoa.pessoa.Endereco;
import pricipal.pessoa.pessoa.Funcionario;

/**
 *
 * @author atdan
 */
@Named
@ViewScoped
public class ManagerFuncionario implements Serializable {

    @EJB
    private FuncionarioServico funcionarioServico;

    private Funcionario funcionario;
    private List<Funcionario> funcionarios;
    private List<Estado> estados;
    private Endereco endereco;
    private List<Funcao> funcoes;
    private String termoBusca;

    public ManagerFuncionario() {
        estados = Arrays.asList(Estado.values());
        funcoes = Arrays.asList(Funcao.values());
        

    }

    @PostConstruct
    public void instanciar() {
        funcionario = new Funcionario();
        funcionarios = new ArrayList<>();
        endereco = new Endereco();
        termoBusca="";
        buscarTodos();

    }

    public void salvarFuncionario() {

        try {
            funcionarioServico.salvarFuncionario(funcionario);
            instanciar();
            Mensagem.msg("Funcionario cadastrado com sucesso");

        } catch (Exception e) {
            Mensagem
                    .msg("Erro ao cadastrar funcionário" + e.getMessage());
        }

    }
    
    public void buscarfuncionarios(Long id){
    funcionario = funcionarioServico.find(id);
    
    }

    public void buscarFuncionarioPorTermo() {
        try {
            if (termoBusca != null && !termoBusca.trim().isEmpty()) {
                funcionarios = funcionarioServico.buscarPorNomeOuCpf(termoBusca.trim());
            } else {
                buscarTodos(); // se termo vazio, traz todos
            }
        } catch (Exception e) {
            Mensagem.msg("Erro ao buscar funcionário: " + e.getMessage());
        }
    }

    public void buscarTodos() {
        try {
            funcionarios = funcionarioServico.buscarTodos();
            if (funcionarios == null) {
                funcionarios = new ArrayList<>();
            } else {
                funcionarios.sort(Comparator.comparing(Funcionario::getId));
            }
        } catch (Exception e) {
            funcionarios = new ArrayList<>();
            Mensagem.msg("Erro ao buscar funcionários: " + e.getMessage());
        }
    }

    public void buscarFuncionarioPorId(Long id) {
        try {
            funcionario = funcionarioServico.find(id);
        } catch (Exception e) {
            Mensagem.msg("Erro ao buscar funcionário por ID: " + e.getMessage());
        }
    }


    public FuncionarioServico getFuncionarioServico() {
        return funcionarioServico;
    }

    public void setFuncionarioServico(FuncionarioServico funcionarioServico) {
        this.funcionarioServico = funcionarioServico;
    }

    public Funcionario getFuncionario() {
        return funcionario;
    }

    public void setFuncionario(Funcionario funcionario) {
        this.funcionario = funcionario;
    }

    public List<Funcionario> getFuncionarios() {
        return funcionarios;
    }

    public void setFuncionarios(List<Funcionario> funcionarios) {
        this.funcionarios = funcionarios;
    }

    public List<Estado> getEstados() {
        return estados;
    }

    public void setEstados(List<Estado> estados) {
        this.estados = estados;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public void setEndereco(Endereco endereco) {
        this.endereco = endereco;
    }

    public List<Funcao> getFuncoes() {
        return funcoes;
    }

    public void setFuncoes(List<Funcao> funcoes) {
        this.funcoes = funcoes;
    }

}
