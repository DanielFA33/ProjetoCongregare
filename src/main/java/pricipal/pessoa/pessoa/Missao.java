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

/**
 *
 * @author atdan
 */
@Entity
@Table(name = "missao")
public class Missao  implements Serializable{

    @Id
    @SequenceGenerator(name = "seq_missao", sequenceName = "seq_missao",     allocationSize = 1 // 🔥 ESSENCIAL
)
    @GeneratedValue(generator = "seq_missao", strategy = GenerationType.SEQUENCE)
    private Long id;

   @Column(precision = 10, scale = 2)
private BigDecimal valor;

    @Temporal(TemporalType.DATE)
    private Date data;

    @ManyToOne
    @JoinColumn(name = "membro_id")
    private Membro membro;

    @ManyToOne
    @JoinColumn(name = "congregacao_id")
    private Congregacao congregacao;
    
    @Column(nullable = false)
private boolean fechado = false; 
    
    private ClienteIgreja cliente;

    
       @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    public Missao() {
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




    public Date getData() {
        return data;
    }

    public void setData(Date data) {
        this.data = data;
    }

    public Membro getMembro() {
        return membro;
    }

    public void setMembro(Membro membro) {
        this.membro = membro;
    }

    public Congregacao getCongregacao() {
        return congregacao;
    }

    public void setCongregacao(Congregacao congregacao) {
        this.congregacao = congregacao;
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

    public ClienteIgreja getCliente() {
        return cliente;
    }

    public void setCliente(ClienteIgreja cliente) {
        this.cliente = cliente;
    }

    
    
}
