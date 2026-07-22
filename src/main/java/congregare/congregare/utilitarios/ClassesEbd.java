///*
// * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
// * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
// */
package congregare.congregare.utilitarios;
//
///**
// *
// * @author atdan
// */
public enum ClassesEbd {   
   

    ANA("Ana"),
    ABRAAO("Abraão"),
    JOVENS("Daniel Ester"),
    DISCIPULADO("Discipulado"),
    CRIANCAS("Crianças"),
    JUNIORES("Juniores"),
    ADOLESCENTES("Adolescentes");

    private final String descricao; // Campo para armazenar o valor descritivo.

    // Construtor privado
    private ClassesEbd(String descricao) {
        this.descricao = descricao;
    }

    public static ClassesEbd getANA() {
        return ANA;
    }

    public static ClassesEbd getABRAAO() {
        return ABRAAO;
    }

    public static ClassesEbd getJOVENS() {
        return JOVENS;
    }

    public static ClassesEbd getCRIANCAS() {
        return CRIANCAS;
    }

    public static ClassesEbd getJUNIORES() {
        return JUNIORES;
    }

    public static ClassesEbd getADOLESCENTES() {
        return ADOLESCENTES;
    }

    public String getDescricao() {
        return descricao;
    }

    public static ClassesEbd getDISCIPULADO() {
        return DISCIPULADO;
    }
    
}


