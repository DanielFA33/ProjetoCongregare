/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package congregare.congregare.utilitarios;

/**
 *
 * @author atdan
 */
public enum Estado {

    AC("Acre "),
    AL("Alagoas "),
    AP("Amapá "),
    AM("Amazonas "),
    BA("Bahia "),
    CE("Ceará "),
    ES("Espírito Santo "),
    GO("Goiás "),
    MA("Maranhão "),
    MT("Mato Grosso "),
    MS("Mato Grosso"),
    MG("Minas Gerais "),
    PA("Pará "),
    PB("Paraíba "),
    PR("Paraná "),
    PE("Pernambuco "),
    PI("Piauí "),
    RJ("Rio de Janeiro"),
    RN(""),
    RS("Rio Grande do Sul"),
    RO("Rondônia "),
    RR("Roraima "),
    SC("Santa Catarina "),
    SP("São Paulo"),
    SE("Sergipe"),
    TO("Tocantins");    

    private final String descricao;

    private Estado(String descricao) {
        this.descricao = descricao;
    }

    public static Estado getAC() {
        return AC;
    }

    public static Estado getAL() {
        return AL;
    }

    public static Estado getAP() {
        return AP;
    }

    public static Estado getAM() {
        return AM;
    }

    public static Estado getBA() {
        return BA;
    }

    public static Estado getCE() {
        return CE;
    }

    public static Estado getES() {
        return ES;
    }

    public static Estado getGO() {
        return GO;
    }

    public static Estado getMA() {
        return MA;
    }

    public static Estado getMT() {
        return MT;
    }

    public static Estado getMS() {
        return MS;
    }

    public static Estado getMG() {
        return MG;
    }

    public static Estado getPA() {
        return PA;
    }

    public static Estado getPB() {
        return PB;
    }

    public static Estado getPR() {
        return PR;
    }

    public static Estado getPE() {
        return PE;
    }

    public static Estado getPI() {
        return PI;
    }

    public static Estado getRJ() {
        return RJ;
    }

    public static Estado getRN() {
        return RN;
    }

    public static Estado getRS() {
        return RS;
    }

    public static Estado getRO() {
        return RO;
    }

    public static Estado getRR() {
        return RR;
    }

    public static Estado getSC() {
        return SC;
    }

    public static Estado getSP() {
        return SP;
    }

    public static Estado getSE() {
        return SE;
    }

    public static Estado getTO() {
        return TO;
    }

    public String getDescricao() {
        return descricao;
    }

}
