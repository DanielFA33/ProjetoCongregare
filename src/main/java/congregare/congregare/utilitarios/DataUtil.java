/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package congregare.congregare.utilitarios;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 *
 * @author atdan
 */
public class DataUtil {
    
    
  public static LocalDate StrinToDate(String dataRecebida) throws ParseException {
    // Definindo o formato da data
    SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
    
    // Convertendo a string para um objeto Date
    Date data = formato.parse(dataRecebida);
    
    // Convertendo o Date para LocalDate
    LocalDate dataFormatada = data.toInstant()
                                  .atZone(ZoneId.systemDefault())
                                  .toLocalDate();
    
    return dataFormatada;
  }
}
