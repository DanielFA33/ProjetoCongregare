/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package congregare.congregare.utilitarios;

/**
 *
 * @author atdan
 */
public enum Genero {

    MASCULINO("Masculino"),
    FEMENINO("Femenino"),
    OUTROS("Outros");

    private final String descricao;

    private Genero(String descricao) {
        this.descricao = descricao;
    }

    public static Genero getMASCULINO() {
        return MASCULINO;
    }

    public static Genero getFEMENINO() {
        return FEMENINO;
    }

    public static Genero getOUTROS() {
        return OUTROS;
    }

    public String getDescricao() {
        return descricao;
    }

}
