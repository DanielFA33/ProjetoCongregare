/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package congregare.congregare.utilitarios;

/**
 *
 * @author atdan
 */
public enum Funcao {
    
    
    PASTOR("Pastor"),
    TESOUREIRO("Tesoureiro"),
    ZELADOR("Zelador"),
    MOTORISTA("Motorista"),
    SECRETARIO ("SECRETARIO"),
    PINTOR("Pintor"),
    COZINHEIRO("Cozinheiro"),
    ELETRICISTA("Eletricista");
    

    private  final String descricao;
    
    private Funcao (String descricao){
            this.descricao = descricao;
    
    
    }

    public static Funcao getPASTOR() {
        return PASTOR;
    }

    public static Funcao getTESOUREIRO() {
        return TESOUREIRO;
    }

    public static Funcao getZELADOR() {
        return ZELADOR;
    }

    public static Funcao getMOTORISTA() {
        return MOTORISTA;
    }

    public static Funcao getSECRETARIO() {
        return SECRETARIO;
    }

    public static Funcao getPINTOR() {
        return PINTOR;
    }

    public static Funcao getCOZINHEIRO() {
        return COZINHEIRO;
    }

    public static Funcao getELETRICISTA() {
        return ELETRICISTA;
    }

    public String getDescricao() {
        return descricao;
    }
    
}
