/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package membro.membro.generico;

import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

/**
 *
 * @author atdan
 */
@MappedSuperclass
public abstract class MembroGenerico implements Serializable{
    
    
    public  Boolean ativo;
    
    
    @Temporal(TemporalType.TIMESTAMP)
    public Date dataCadastro;
    
    @Temporal(TemporalType.TIMESTAMP)
    public Date dataAtualizacao;

    public MembroGenerico() {
        ativo = Boolean.TRUE;
        
        setDataCadastro(new Date());
    } 
    

    public Boolean getAtivo() {
        return ativo;
    }
    
    public Boolean getFalse(){
    
        return false;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public Date getDataCadastro() {
        return dataCadastro;
    }

    private void setDataCadastro(Date dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public Date getDataAtualizacao() {
        return dataAtualizacao;
    }

    public void setDataAtualizacao(Date dataAtualizacao) {
        this.dataAtualizacao = dataAtualizacao;
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 97 * hash + Objects.hashCode(this.ativo);
        hash = 97 * hash + Objects.hashCode(this.dataCadastro);
        hash = 97 * hash + Objects.hashCode(this.dataAtualizacao);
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
        final MembroGenerico other = (MembroGenerico) obj;
        if (!Objects.equals(this.ativo, other.ativo)) {
            return false;
        }
        if (!Objects.equals(this.dataCadastro, other.dataCadastro)) {
            return false;
        }
        return Objects.equals(this.dataAtualizacao, other.dataAtualizacao);
    }

 
    
}
