/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pricipal.pessoa.pessoa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 *
 * @author atdan
 */
@Entity
@Table(name = "permissao")
public class Permissao implements Serializable {


    @Id
    @Column(nullable = false, unique = true, length = 50)
    private String nome;

    @ManyToMany(mappedBy = "permissoes")
    private Set<Usuario> usuarios = new HashSet<>();

    public Permissao() {
    }  

 

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Set<Usuario> getUsuarios() {
        return usuarios;
    }

    public void setUsuarios(Set<Usuario> usuarios) {
        this.usuarios = usuarios;
    }
    
    @Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Permissao)) return false;
    Permissao that = (Permissao) o;
    return nome.equals(that.nome);
}

@Override
public int hashCode() {
    return nome.hashCode();
}

}






    

