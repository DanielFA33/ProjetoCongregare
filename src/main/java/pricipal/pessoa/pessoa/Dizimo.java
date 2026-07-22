/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pricipal.pessoa.pessoa;


import com.br.congregare.cliente.ClienteIgreja;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import membro.membro.generico.MembroGenerico;

/**
 *
 * @author atdan
 */
@Entity
@Table(name = "dizimos")
public class Dizimo extends MembroGenerico implements Serializable{

    @Id
    @SequenceGenerator(name = "seq_dizimo", sequenceName = "seq_dizimo",     allocationSize = 1 // 🔥 ESSENCIAL
)
    @GeneratedValue(generator = "seq_dizimo", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Temporal(TemporalType.DATE)
    private Date data;

    private String nome;

    @Column(precision = 10, scale = 2)
private BigDecimal valor; 



    @Column(nullable = false)
    private boolean fechado = false;

    @ManyToOne
    private Membro membro;

    @Column(name = "cliente_id", nullable = false)
private Long clienteId;

    
       @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    public Dizimo() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

 
    public Membro getMembro() {
        return membro;
    }

    public void setMembro(Membro membro) {
        this.membro = membro;
    }

    public Date getData() {
        return data;
    }

    public void setData(Date data) {
        this.data = data;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public boolean isFechado() {
        return fechado;
    }

    public void setFechado(boolean fechado) {
        this.fechado = fechado;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }


}
