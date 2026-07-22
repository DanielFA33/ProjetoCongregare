/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pricipal.pessoa.pessoa;

import com.br.congregare.cliente.ClienteIgreja;
import congregare.congregare.utilitarios.Estado;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import membro.membro.generico.MembroGenerico;

/**
 *
 * @author atdan
 */
@Entity
@Table(name = "congregacao")
public class Congregacao extends MembroGenerico implements Serializable {

    @Id
    @SequenceGenerator(
        name = "seq_congregacao",
        sequenceName = "seq_congregacao",
        allocationSize = 1
    )
    @GeneratedValue(generator = "seq_congregacao", strategy = GenerationType.SEQUENCE)
    private Long id;

    private String nome;
    private String nomeDirigente;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "endereco_id")
    private Endereco endereco;

    @Enumerated(EnumType.STRING)
    private Estado estado;

    @OneToMany(mappedBy = "congregacao")
    private List<Missao> missoes;

    @OneToMany(mappedBy = "congregacao")
    private List<Ofertas> ofertas;

    @OneToMany(mappedBy = "congregacao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Membro> membros = new ArrayList<>();

    @Column(unique = true)
    private String codigo;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private ClienteIgreja cliente;

    public Congregacao() {
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getNomeDirigente() {
        return nomeDirigente;
    }

    public void setNomeDirigente(String nomeDirigente) {
        this.nomeDirigente = nomeDirigente;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public void setEndereco(Endereco endereco) {
        this.endereco = endereco;
    }

    public List<Membro> getMembros() {
        return membros;
    }

    public void setMembros(List<Membro> membros) {
        this.membros = membros;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public List<Missao> getMissoes() {
        return missoes;
    }

    public void setMissoes(List<Missao> missoes) {
        this.missoes = missoes;
    }

    public List<Ofertas> getOfertas() {
        return ofertas;
    }

    public void setOfertas(List<Ofertas> ofertas) {
        this.ofertas = ofertas;
    }


    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public ClienteIgreja getCliente() {
        return cliente;
    }

    public void setCliente(ClienteIgreja cliente) {
        this.cliente = cliente;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

 
    

}
