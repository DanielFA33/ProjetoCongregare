package congregare.congregare.utilitarios;

import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.util.JRLoader;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.naming.InitialContext;
import javax.sql.DataSource;
import pricipal.pessoa.pessoa.Congregacao;
import pricipal.pessoa.pessoa.Missao;

@WebServlet("/relatorio/comprovanteMissao")
public class ComprovanteMissaoServlet extends HttpServlet {

    @EJB
    CongregacaoServico congregacaoservico;
    private List<Congregacao> congregacoes;

    private Missao missao;// ajuste o pacote/nome

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String idStr = request.getParameter("id");
        if (idStr == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Parâmetro id é obrigatório.");
            return;
        }

        try {
            Long id = Long.parseLong(idStr);
            // Buscar missão/dízimo no banco
           Missao missao = congregacaoservico.buscarMissaoPorId(id); // você precisa implementar isso

if (missao == null) {
    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Registro não encontrado");
    return;
}

       

            Map<String, Object> parametros = new HashMap<>();
            parametros.put("nome", missao.getMembro().getNome());
            parametros.put("valor", missao.getValor());
            parametros.put("data", missao.getData());

            InputStream logoStream = getClass().getResourceAsStream("/relatorios/logo.jpg");
            if (logoStream != null) {
                BufferedImage logo = ImageIO.read(logoStream);
                parametros.put("logo", logo);
            } else {
                System.out.println("Logo da igreja não encontrado.");
            }

            InputStream jasperStream = getClass().getResourceAsStream("/relatorios/ComprovanteMissao.jasper");
            if (jasperStream == null) {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Relatório não encontrado.");
                return;
            }

            JasperReport jasperReport = (JasperReport) JRLoader.loadObject(jasperStream);

            // Se o relatório usa conexão ao BD:
            InitialContext ctx = new InitialContext();
            DataSource ds = (DataSource) ctx.lookup("jdbc/congregare"); // ajuste para seu JNDI
            try (Connection conn = ds.getConnection()) {
                JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parametros, conn);
                response.setContentType("application/pdf");
                response.setHeader("Content-Disposition", "inline; filename=comprovante.pdf");
                JasperExportManager.exportReportToPdfStream(jasperPrint, response.getOutputStream());
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500, "Erro ao gerar relatório: " + e.getMessage());
        }
    }

    public CongregacaoServico getCongregacaoservico() {
        return congregacaoservico;
    }

    public void setCongregacaoservico(CongregacaoServico congregacaoservico) {
        this.congregacaoservico = congregacaoservico;
    }

    public List<Congregacao> getCongregacoes() {
        return congregacoes;
    }

    public void setCongregacoes(List<Congregacao> congregacoes) {
        this.congregacoes = congregacoes;
    }

    public Missao getMissao() {
        return missao;
    }

    public void setMissao(Missao missao) {
        this.missao = missao;
    }
    
    
}
