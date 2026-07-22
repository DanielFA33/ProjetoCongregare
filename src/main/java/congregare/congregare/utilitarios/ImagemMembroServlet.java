/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package congregare.congregare.utilitarios;

import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import pricipal.pessoa.pessoa.Membro;

/**
 *
 * @author atdan
 */

@WebServlet("/imagemMembro")
public class ImagemMembroServlet extends HttpServlet{
    
     @EJB
    private MembroServico  membroServico;
     
     @Override
protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    String idStr = req.getParameter("id");
    if (idStr != null && !idStr.trim().isEmpty()) {
        try {
            Long id = Long.parseLong(idStr);
            Membro membro = membroServico.buscarPorId(id);
            
            if (membro != null && membro.getFoto() != null && membro.getFoto().length > 0) {
                byte[] foto = membro.getFoto();
                
                // 1. Configura os cabeçalhos obrigatórios para o navegador processar a foto
                resp.setContentType("image/jpeg");
                resp.setContentLength(foto.length);
                
                // 2. Despeja e força o envio total dos bytes
                resp.getOutputStream().write(foto);
                resp.getOutputStream().flush(); // Força a saída dos dados para a tela
                resp.getOutputStream().close(); // Fecha o fluxo com segurança
                return;
            }
        } catch (NumberFormatException e) {
            // Caso o ID enviado na URL seja inválido ou corrompido
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
    }
    
    // Se não encontrar o membro ou a foto, envia o erro 404
    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
}


//    @Override
//    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
//        String idStr = req.getParameter("id");
//
//        if (idStr != null) {
//            Long id = Long.parseLong(idStr);
//            Membro membro = membroServico.buscarPorId(id);
//
//            if (membro != null && membro.getFoto() != null) {
//                resp.setContentType("image/jpeg");
//                resp.getOutputStream().write(membro.getFoto());
//            } else {
//                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
//            }
//        }
//    }

}
