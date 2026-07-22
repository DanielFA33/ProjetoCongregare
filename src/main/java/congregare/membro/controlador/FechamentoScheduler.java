/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package congregare.membro.controlador;

import congregare.congregare.utilitarios.CongregacaoServico;
import jakarta.ejb.EJB;
import jakarta.ejb.Schedule;
import jakarta.ejb.Stateless;

/**
 *
 * @author atdan
 */

    @Stateless

public class FechamentoScheduler {
    
    

    @EJB
    private CongregacaoServico congregacaoServico;

//    @Schedule(hour = "0", minute = "0", second = "0", persistent = false)
    public void gerarFechamento() {
        congregacaoServico.gerarFechamentoDiario();
    }
    
    
}
    

