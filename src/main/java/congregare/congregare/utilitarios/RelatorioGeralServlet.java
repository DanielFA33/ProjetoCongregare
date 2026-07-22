package congregare.congregare.utilitarios;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.util.JRLoader;

import javax.naming.InitialContext;
import javax.sql.DataSource;
import javax.imageio.ImageIO;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Statement;

import java.util.HashMap;
import java.util.Map;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.sql.Date;




@WebServlet("/relatorio/Relatorio")
public class RelatorioGeralServlet extends HttpServlet {
    
    
    // ... imports adicionais

@Override
protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {

    try {
        String tipo = request.getParameter("tipo");
        String dataInicioStr = request.getParameter("dataInicio");
        String dataFimStr = request.getParameter("dataFim");

        if (tipo == null || dataInicioStr == null || dataFimStr == null) {
            throw new IllegalArgumentException("Parâmetros obrigatórios não informados.");
        }

        // ✅ normaliza para DATE (sem hora)
        long iniMs = Long.parseLong(dataInicioStr);
        long fimMs = Long.parseLong(dataFimStr);

        LocalDate ini = Instant.ofEpochMilli(iniMs).atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate fim = Instant.ofEpochMilli(fimMs).atZone(ZoneId.systemDefault()).toLocalDate();

        Date dataInicio = Date.valueOf(ini);
        Date dataFim = Date.valueOf(fim);
        String congregacaoIdStr = request.getParameter("congregacaoId");
String nomeCongregacao  = request.getParameter("nomeCongregacao");

if (nomeCongregacao == null) nomeCongregacao = "";


        HttpSession session = request.getSession(false);
        String tenantSchema = null;

        if (session != null) {
            Object t = session.getAttribute("tenant");
            if (t != null) tenantSchema = t.toString();
        }

        if (tenantSchema == null || tenantSchema.isBlank()) {
            throw new SecurityException("Sessão expirada ou tenant não identificado.");
        }

        if (!tenantSchema.matches("[a-zA-Z0-9_]+")) {
            throw new SecurityException("Tenant inválido.");
        }

        String arquivoJasper;
        switch (tipo) {
            case "Dizimos":
                arquivoJasper = "/relatorios/RelatorioDizimos.jasper";
                break;
            case "Missoes":
                arquivoJasper = "/relatorios/RelatorioMissoes.jasper";
                break;
            case "Ofertas":
                arquivoJasper = "/relatorios/RelatorioOfertas.jasper";
                break;
            case "Fechamento":
                arquivoJasper = "/relatorios/RelatorioFechamento.jasper";
                break;
            default:
                throw new IllegalArgumentException("Tipo inválido.");
        }

        Map<String, Object> parametros = new HashMap<>();
        parametros.put("dataInicio", dataInicio);
        parametros.put("dataFim", dataFim);
        parametros.put("nomeCongregacao", nomeCongregacao);

if (congregacaoIdStr != null && !congregacaoIdStr.isBlank()) {
    parametros.put("congregacaoId", Long.parseLong(congregacaoIdStr));
} else {
    parametros.put("congregacaoId", null);
}


        InputStream logo = getClass().getResourceAsStream("/relatorios/logo.jpg");
        if (logo != null) {
            BufferedImage img = ImageIO.read(logo);
            parametros.put("logo", img);
        }

        InputStream jasperStream = getClass().getResourceAsStream(arquivoJasper);
        if (jasperStream == null) {
            throw new RuntimeException("Arquivo .jasper não encontrado: " + arquivoJasper);
        }

        JasperReport jasperReport = (JasperReport) JRLoader.loadObject(jasperStream);

        DataSource ds = (DataSource) new InitialContext().lookup("jdbc/congregare");

        try (Connection connection = ds.getConnection()) {
            
              try (Statement st = connection.createStatement()) {
        st.execute("SET search_path TO " + tenantSchema + ", public");


            }

                JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parametros, connection);

            byte[] pdf = JasperExportManager.exportReportToPdf(jasperPrint);

            try (Statement st = connection.createStatement()) {
                st.execute("SET search_path TO public");
            }

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "inline; filename=relatorio.pdf");
            response.setContentLength(pdf.length);
            response.getOutputStream().write(pdf);
        }

    } catch (Exception e) {
        e.printStackTrace();
        throw new ServletException("Erro ao gerar relatório", e);
    }
}


}
