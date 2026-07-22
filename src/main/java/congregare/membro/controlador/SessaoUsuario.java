/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package congregare.membro.controlador;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import pricipal.pessoa.pessoa.Usuario;

/**
 *
 * @author atdan
 */
@Named
@SessionScoped
public class SessaoUsuario implements Serializable {

    private Usuario usuario;

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getNomeIgreja() {
        return usuario != null && usuario.getCliente() != null
                ? usuario.getCliente().getNomeIgreja()
                : "";
    }
}
