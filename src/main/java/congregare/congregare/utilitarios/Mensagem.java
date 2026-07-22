/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package congregare.congregare.utilitarios;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

/**
 *
 * @author atdan
 */
public class Mensagem {
    
    public static void msg(String mensagem){
    
        FacesContext.getCurrentInstance().addMessage(null,new FacesMessage(mensagem));
        
    }
    
       public static void mensagem(String texto) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Informação", texto));
    }

    public static void erro(String texto) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", texto));
    }
    
    public static void msgAlerta(String mensagem) {
    FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_WARN, mensagem, null);
    FacesContext.getCurrentInstance().addMessage(null, message);
}

    
}
