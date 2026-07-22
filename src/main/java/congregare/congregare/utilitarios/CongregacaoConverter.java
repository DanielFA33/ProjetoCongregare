/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package congregare.congregare.utilitarios;

/**
 *
 * @author atdan
 */


import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;
import jakarta.inject.Inject;
import congregare.congregare.utilitarios.CongregacaoServico;
import jakarta.ejb.EJB;
import pricipal.pessoa.pessoa.Congregacao;

@FacesConverter(value = "congregacaoConverter", managed = true)
public class CongregacaoConverter implements Converter<Congregacao> {

    @EJB
    private CongregacaoServico congregacaoServico;

    @Override
    public Congregacao getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        try {
            Long id = Long.valueOf(value);
            return congregacaoServico.find(id);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Congregacao congregacao) {
        if (congregacao == null || congregacao.getId() == null) {
            return "";
        }
        return congregacao.getId().toString();
    }
}
