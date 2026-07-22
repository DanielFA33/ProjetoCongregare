/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package membro.membro.generico;

/**
 *
 * @author atdan
 */
import com.br.congregare.dto.ViaCepResponse;
import com.google.gson.Gson;
import jakarta.ejb.Stateless;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

@Stateless
public class CepServico {
    
   public ViaCepResponse buscarPorCep(String cep) {
    try {
        String cepLimpo = cep.replaceAll("\\D", "");

        if (cepLimpo.length() != 8) {
            return null;
        }

        String urlStr = "http://viacep.com.br/ws/" + cepLimpo + "/json/";
        URL url = new URL(urlStr);
        HttpURLConnection conexao = (HttpURLConnection) url.openConnection();
        conexao.setRequestMethod("GET");
        conexao.setConnectTimeout(5000);
        conexao.setReadTimeout(5000);

        int status = conexao.getResponseCode();
        if (status != 200) {
            return null;
        }

        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(conexao.getInputStream(), java.nio.charset.StandardCharsets.UTF_8))) {

            StringBuilder resposta = new StringBuilder();
            String linha;
            while ((linha = in.readLine()) != null) {
                resposta.append(linha);
            }

            Jsonb jsonb = JsonbBuilder.create();
            return jsonb.fromJson(resposta.toString(), ViaCepResponse.class);
        } finally {
            conexao.disconnect();
        }

    } catch (Exception e) {
        e.printStackTrace();
        return null;
    }
}

}