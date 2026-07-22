/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package congregare.congregare.utilitarios;

/**
 *
 * @author atdan
 */
public enum SubscriptionStatus {
    
      ATIVA("Ativa"),
    INADIMPLENTE("Inadimplente"),
    CANCELADA("Cancelada");
    
     private final String descricao;

    private SubscriptionStatus(String descricao) {
        this.descricao = descricao;
    }

    public static SubscriptionStatus getATIVA() {
        return ATIVA;
    }

    public static SubscriptionStatus getINADIMPLENTE() {
        return INADIMPLENTE;
    }

    public static SubscriptionStatus getCANCELADA() {
        return CANCELADA;
    }

    public String getDescricao() {
        return descricao;
    }
    
    
}
