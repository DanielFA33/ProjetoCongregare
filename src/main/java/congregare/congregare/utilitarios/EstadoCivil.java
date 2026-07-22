/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package congregare.congregare.utilitarios;

/**
 *
 * @author atdan
 */
public enum EstadoCivil {

    CASADO("Casado"),
    SOLTEIRO("Solteiro"),
    VIUVO("Viuvo"),
    UNIAO_ESTAVEL("Uniao Estavel");

    private final String descricao;

    private EstadoCivil(String descricao) {
        this.descricao = descricao;
    }

    public static EstadoCivil getCASADO() {
        return CASADO;
    }

    public static EstadoCivil getSOLTEIRO() {
        return SOLTEIRO;
    }

    public static EstadoCivil getVIUVO() {
        return VIUVO;
    }

    public static EstadoCivil getUNIAO_ESTAVEL() {
        return UNIAO_ESTAVEL;
    }

    public String getDescricao() {
        return descricao;
    }
    
    
}
