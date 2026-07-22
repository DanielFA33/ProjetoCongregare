package br.com.sistema.manager;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import java.io.IOException;
import java.io.Serializable;
import java.util.Date;

@Named
@RequestScoped
public class RelatorioManager implements Serializable {

    private String tipoRelatorio;
    private Date dataInicio;
    private Date dataFim;

    public void gerarRelatorio() {
        try {
            if (tipoRelatorio == null || dataInicio == null || dataFim == null) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN,
                                "Atenção", "Selecione o tipo de relatório e as datas."));
                return;
            }

            FacesContext facesContext = FacesContext.getCurrentInstance();
            String url = facesContext.getExternalContext().getRequestContextPath()
                    + "/RelatorioServlet?tipo=" + tipoRelatorio
                    + "&dataInicio=" + dataInicio.getTime()
                    + "&dataFim=" + dataFim.getTime();

            // Redireciona para o servlet (vai gerar e abrir o PDF)
            facesContext.getExternalContext().redirect(url);

        } catch (IOException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Erro", "Erro ao gerar relatório: " + e.getMessage()));
            e.printStackTrace();
        }
    }
}
