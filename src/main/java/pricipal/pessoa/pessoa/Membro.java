
package pricipal.pessoa.pessoa;


import com.br.congregare.cliente.ClienteIgreja;
import congregare.congregare.utilitarios.ClassesEbd;
import congregare.congregare.utilitarios.Estado;
import congregare.congregare.utilitarios.EstadoCivil;
import congregare.congregare.utilitarios.Genero;
import jakarta.persistence.Basic;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import membro.membro.generico.MembroGenerico;
import org.eclipse.persistence.annotations.Multitenant;
import org.eclipse.persistence.annotations.MultitenantType;

/**
 *
 * @author atdan
 */


@Entity
@Table(name = "membro_dados")
public class Membro extends MembroGenerico  implements Serializable{

    @Id
@SequenceGenerator(
    name = "seq_membro",
    sequenceName = "seq_membro",
    // 🔥 MUITO IMPORTANTE
    allocationSize = 1
)
    @GeneratedValue(generator = "seq_membro", strategy = GenerationType.SEQUENCE)
    private Long id;

    private String nome;

    private String nomemae;
    
        @Column(name = "batismo_espirito")
     private String batismoespiritosanto;

    private String cpf;

    private String nomepai;

    private String telefone;
    
    private String igreja;
    private String naturalidade;
    private String nacionalidade;
    
    @Temporal(TemporalType.DATE)
private Date datanascimento;

        @Temporal(TemporalType.DATE)
private Date dataBatismo;
        
    private String email;    
    
    private String cargo;
    
    private String batismo;
       @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    
@Lob
@Basic(fetch = FetchType.EAGER) // 🔥 ESSENCIAL
@Column(name = "foto")
private byte[] foto;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "imagem_bytes")
    private byte[] imagemBytes;
    
    
        @Column(name = "imagem_content_type", length = 60)
    private String imagemContentType;

    @Column(name = "imagem_nome", length = 200)
    private String imagemNome;



   @Column(name = "imagem")
    private String imagem;

    
@OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
@JoinColumn(name = "endereco_id")
private Endereco endereco;
    
    @ManyToOne
    private ClienteIgreja cliente;

    
  @ManyToOne
@JoinColumn(name = "id_congregacao")
private Congregacao congregacao;
  
  @OneToMany( mappedBy = "membro")
  private List<Missao> missoes;
  
  
   @OneToMany( mappedBy = "membro")
private List<Dizimo> dizimos;
   

//ENUMS
    @Enumerated(EnumType.STRING)
    private Genero genero;
    
    @Enumerated(EnumType.STRING)
    private EstadoCivil estadocivil;

    @Enumerated(EnumType.STRING)
    private ClassesEbd ebdclasses;
    
        @Enumerated(EnumType.STRING)
    private Estado estado;

    public Membro() {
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

    public String getNomemae() {
        return nomemae;
    }

    public void setNomemae(String nomemae) {
        this.nomemae = nomemae;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getNomepai() {
        return nomepai;
    }

    public void setNomepai(String nomepai) {
        this.nomepai = nomepai;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Genero getGenero() {
        return genero;
    }

    public void setGenero(Genero genero) {
        this.genero = genero;
    }

    public EstadoCivil getEstadocivil() {
        return estadocivil;
    }

    public void setEstadocivil(EstadoCivil estadocivil) {
        this.estadocivil = estadocivil;
    }

    @Override
    public int hashCode() {
        int hash = 5;
        hash = 59 * hash + Objects.hashCode(this.id);
        hash = 59 * hash + Objects.hashCode(this.nome);
        hash = 59 * hash + Objects.hashCode(this.nomemae);
        hash = 59 * hash + Objects.hashCode(this.cpf);
        hash = 59 * hash + Objects.hashCode(this.nomepai);
        hash = 59 * hash + Objects.hashCode(this.telefone);
        hash = 59 * hash + Objects.hashCode(this.email);
        hash = 59 * hash + Objects.hashCode(this.endereco);
        hash = 59 * hash + Objects.hashCode(this.dizimos);
        hash = 59 * hash + Objects.hashCode(this.genero);
        hash = 59 * hash + Objects.hashCode(this.estadocivil);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final Membro other = (Membro) obj;
        if (!Objects.equals(this.nome, other.nome)) {
            return false;
        }
        if (!Objects.equals(this.nomemae, other.nomemae)) {
            return false;
        }
        if (!Objects.equals(this.cpf, other.cpf)) {
            return false;
        }
        if (!Objects.equals(this.nomepai, other.nomepai)) {
            return false;
        }
        if (!Objects.equals(this.telefone, other.telefone)) {
            return false;
        }
        if (!Objects.equals(this.email, other.email)) {
            return false;
        }
        if (!Objects.equals(this.id, other.id)) {
            return false;
        }
        if (!Objects.equals(this.endereco, other.endereco)) {
            return false;
        }
        if (!Objects.equals(this.dizimos, other.dizimos)) {
            return false;
        }
        if (this.genero != other.genero) {
            return false;
        }
        return this.estadocivil == other.estadocivil;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public void setEndereco(Endereco endereco) {
        this.endereco = endereco;
    }

    public List<Dizimo> getDizimos() {
        return dizimos;
        
        
    }

    public void setDizimos(List<Dizimo> dizimos) {
        this.dizimos = dizimos;
    }

    public ClassesEbd getEbdclasses() {
        return ebdclasses;
    }

    public void setEbdclasses(ClassesEbd ebdclasses) {
        this.ebdclasses = ebdclasses;
    }



    public Congregacao getCongregacao() {
        return congregacao;
    }

    public void setCongregacao(Congregacao congregacao) {
        this.congregacao = congregacao;
    }



    public byte[] getFoto() {
        return foto;
    }

    public void setFoto(byte[] foto) {
        this.foto = foto;
    }

    public Date getDatanascimento() {
        return datanascimento;
    }

    public void setDatanascimento(Date datanascimento) {
        this.datanascimento = datanascimento;
    }


    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public String getBatismo() {
        return batismo;
    }

    public void setBatismo(String batismo) {
        this.batismo = batismo;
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

    public Date getDataBatismo() {
        return dataBatismo;
    }

    public void setDataBatismo(Date dataBatismo) {
        this.dataBatismo = dataBatismo;
    }

    public String getNaturalidade() {
        return naturalidade;
    }

    public void setNaturalidade(String naturalidade) {
        this.naturalidade = naturalidade;
    }

    public String getNacionalidade() {
        return nacionalidade;
    }

    public void setNacionalidade(String nacionalidade) {
        this.nacionalidade = nacionalidade;
    }

    public String getIgreja() {
        return igreja;
    }

    public void setIgreja(String igreja) {
        this.igreja = igreja;
    }

    public String getBatismoespiritosanto() {
        return batismoespiritosanto;
    }

    public void setBatismoespiritosanto(String batismoespiritosanto) {
        this.batismoespiritosanto = batismoespiritosanto;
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

    public String getImagem() {
        return imagem;
    }

    public void setImagem(String imagem) {
        this.imagem = imagem;
    }

    public byte[] getImagemBytes() {
        return imagemBytes;
    }

    public void setImagemBytes(byte[] imagemBytes) {
        this.imagemBytes = imagemBytes;
    }

    public String getImagemContentType() {
        return imagemContentType;
    }

    public void setImagemContentType(String imagemContentType) {
        this.imagemContentType = imagemContentType;
    }

    public String getImagemNome() {
        return imagemNome;
    }

    public void setImagemNome(String imagemNome) {
        this.imagemNome = imagemNome;
    }

    
   

  

  
}
