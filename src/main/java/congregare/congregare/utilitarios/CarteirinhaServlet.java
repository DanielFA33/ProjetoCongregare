package congregare.congregare.utilitarios;

/**
 *
 * @author atdan
 */
import com.br.congregare.multitenati.TenantContext;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.util.JRLoader;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import java.util.HashMap;
import java.util.Map;
import pricipal.pessoa.pessoa.Membro;

@WebServlet("/relatorio/carteirinha")
public class CarteirinhaServlet extends HttpServlet {

    @EJB
    MembroServico membroservico;

    private Membro membro;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        String idStr = request.getParameter("id");

        if (idStr == null || idStr.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Parâmetro id obrigatório");
            return;
        }

        try {
            HttpSession session = request.getSession(false);
            String tenant = null;

            System.out.println("=== DEBUG TENANT CARTEIRINHA ===");
            System.out.println("request.getRequestedSessionId(): " + request.getRequestedSessionId());
            System.out.println("session: " + session);

            if (session != null) {
                System.out.println("session.getId(): " + session.getId());
                System.out.println("session tenant bruto: " + session.getAttribute("tenant"));
                System.out.println("session clienteLogado: " + session.getAttribute("clienteLogado"));
                System.out.println("session usuarioLogado: " + session.getAttribute("usuarioLogado"));

                Object tenantObj = session.getAttribute("tenant");
                if (tenantObj != null) {
                    tenant = tenantObj.toString();
                }
            }

            System.out.println("tenant final: [" + tenant + "]");

            if (tenant == null || tenant.isBlank() || "public".equalsIgnoreCase(tenant)) {
                response.setContentType("text/plain; charset=UTF-8");
                response.getWriter().println("DEBUG ERRO TENANT");
                response.getWriter().println("requestedSessionId = " + request.getRequestedSessionId());
                response.getWriter().println("session = " + session);
                response.getWriter().println("tenant = " + tenant);
                return;
            }
            TenantContext.setTenant(tenant);

            Long id = Long.parseLong(idStr);
            Membro membro = membroservico.buscarPorId(id);

            if (membro == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Membro não encontrado");
                return;
            }

Map<String, Object> parametros = new HashMap<>();
parametros.put("nome", valor(membro.getNome()));
parametros.put("cpf", valor(membro.getCpf()));
parametros.put("nomeMae", valor(membro.getNomemae()));
parametros.put("nomePai", valor(membro.getNomepai()));
parametros.put("funcao", valor(membro.getCargo()));
parametros.put("estado", membro.getEstado());
parametros.put("Batismo", valor(membro.getBatismo()));
parametros.put("matricula", membro.getId());
parametros.put("naturalidade", valor(membro.getNaturalidade()));
parametros.put("nacionalidade", valor(membro.getNacionalidade()));
parametros.put("congregacao", valor(membro.getIgreja()));

BufferedImage foto = null;
if (membro.getFoto() != null && membro.getFoto().length > 0) {
    foto = ImageIO.read(new ByteArrayInputStream(membro.getFoto()));
} else {
    try (InputStream imgDefault = getClass().getResourceAsStream("/imagens/semFoto.png")) {
        if (imgDefault != null) {
            foto = ImageIO.read(imgDefault);
        }
    }
}
parametros.put("foto", foto);

// AQUI ESTÁ A CORREÇÃO
InputStream imagemFundo = getClass().getResourceAsStream("/relatorios/Slide1.JPG");
if (imagemFundo == null) {
    throw new RuntimeException("Imagem de fundo não encontrada em /relatorios/Slide1.JPG");
}
parametros.put("IMAGEM_FUNDO", imagemFundo);

InputStream jasperStream = getClass().getResourceAsStream("/relatorios/carteirinhaMambro.jasper");
if (jasperStream == null) {
    throw new RuntimeException("Arquivo .jasper não encontrado em /relatorios/carteirinhaMambro.jasper");
}

JasperReport jasperReport = (JasperReport) JRLoader.loadObject(jasperStream);

JasperPrint jasperPrint = JasperFillManager.fillReport(
        jasperReport,
        parametros,
        new JREmptyDataSource()
);

response.setContentType("application/pdf");
response.setHeader("Content-Disposition", "inline; filename=carteirinha_" + id + ".pdf");

JasperExportManager.exportReportToPdfStream(jasperPrint, response.getOutputStream());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID inválido");

        } catch (SecurityException e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, e.getMessage());

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Erro ao gerar carteirinha. Verifique o log do servidor.");
        } finally {
            TenantContext.clear();
        }
    }

    private String valor(Object o) {
        return o == null ? "" : o.toString();
    }

}
