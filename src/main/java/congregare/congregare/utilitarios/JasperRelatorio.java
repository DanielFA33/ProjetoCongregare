/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package congregare.congregare.utilitarios;

import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.Connection;
import java.util.Map;
import javax.sql.DataSource;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;

/**
 *
 * @author atdan
 */

@Stateless
public class JasperRelatorio {

    @Resource(lookup = "jdbc/congregare") // Caso você deseje usar DataSource em outros relatórios
    private DataSource dataSource;

    public byte[] gerarRelatorioPDF(InputStream caminhoRelatorio, Map<String, Object> parametros) throws Exception {
        // Aqui utilizamos um datasource vazio, pois os dados já estão nos parâmetros
        JasperPrint jasperPrint = JasperFillManager.fillReport(caminhoRelatorio, parametros, new JREmptyDataSource());
        return JasperExportManager.exportReportToPdf(jasperPrint);
    }
}


