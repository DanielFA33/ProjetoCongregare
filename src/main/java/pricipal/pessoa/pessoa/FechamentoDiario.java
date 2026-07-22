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
@Table(name = "fechamento")
public class FechamentoDiario implements Serializable {

    @Id
    @SequenceGenerator(name = "seq_fechamento", sequenceName = "seq_fechamento",     allocationSize = 1 // 🔥 ESSENCIAL
)
    @GeneratedValue(generator = "seq_fechamento", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Temporal(TemporalType.DATE)
    private Date dataFechamento;

    @Temporal(TemporalType.TIMESTAMP)
    private Date horaFechamento;
    
    @Column(nullable = false)
private boolean fechado = false; 


    private String descricao;

    private BigDecimal totalSaidas;
    private BigDecimal totalDizimos;
    private BigDecimal totalOfertas;
    private BigDecimal totalMissoes;
    private BigDecimal totalEntradas;
    private BigDecimal saldoFinal;

    private String usuarioResponsavel;

    @Column(length = 500)
    private String observacoes;

    @ManyToOne
    @JoinColumn(name = "congregacao_id")
    private Congregacao congregacao;
    
    
       @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    public FechamentoDiario() {
    }

    private ClienteIgreja cliente;
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getDataFechamento() {
        return dataFechamento;
    }

    public void setDataFechamento(Date dataFechamento) {
        this.dataFechamento = dataFechamento;
    }

    public Date getHoraFechamento() {
        return horaFechamento;
    }

    public void setHoraFechamento(Date horaFechamento) {
        this.horaFechamento = horaFechamento;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getTotalSaidas() {
        return totalSaidas;
    }

    public void setTotalSaidas(BigDecimal totalSaidas) {
        this.totalSaidas = totalSaidas;
    }

    public BigDecimal getTotalDizimos() {
        return totalDizimos;
    }

    public void setTotalDizimos(BigDecimal totalDizimos) {
        this.totalDizimos = totalDizimos;
    }

    public BigDecimal getTotalOfertas() {
        return totalOfertas;
    }

    public void setTotalOfertas(BigDecimal totalOfertas) {
        this.totalOfertas = totalOfertas;
    }

    public BigDecimal getTotalMissoes() {
        return totalMissoes;
    }

    public void setTotalMissoes(BigDecimal totalMissoes) {
        this.totalMissoes = totalMissoes;
    }

    public BigDecimal getTotalEntradas() {
        return totalEntradas;
    }

    public void setTotalEntradas(BigDecimal totalEntradas) {
        this.totalEntradas = totalEntradas;
    }

    public BigDecimal getSaldoFinal() {
        return saldoFinal;
    }

    public void setSaldoFinal(BigDecimal saldoFinal) {
        this.saldoFinal = saldoFinal;
    }

    public String getUsuarioResponsavel() {
        return usuarioResponsavel;
    }

    public void setUsuarioResponsavel(String usuarioResponsavel) {
        this.usuarioResponsavel = usuarioResponsavel;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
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

   
