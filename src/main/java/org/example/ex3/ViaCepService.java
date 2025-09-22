package org.example.ex3;

import java.io.IOException;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Serviço simplificado para consultar a API do ViaCEP
 * Usa apenas bibliotecas padrão do Java para evitar conflitos de dependência
 */
public class ViaCepService {
    private static final String BASE_URL = "https://viacep.com.br/ws";

    /**
     * Consulta CEP na API ViaCEP
     * @param cep CEP a ser consultado (formato: 00000-000 ou 00000000)
     * @return String com a resposta JSON da API
     */
    public String consultarCepJson(String cep) throws IOException {
        String url = BASE_URL + "/" + cep + "/json/";
        return fazerRequisicaoHttp(url);
    }

    /**
     * Consulta endereço por UF, cidade e logradouro
     * @param uf Unidade Federativa (ex: SP)
     * @param cidade Nome da cidade (ex: São Paulo)
     * @param logradouro Nome do logradouro (ex: Avenida Paulista)
     * @return String com a resposta JSON da API
     */
    public String consultarEnderecoJson(String uf, String cidade, String logradouro) throws IOException {
        String encodedCidade = URLEncoder.encode(cidade, StandardCharsets.UTF_8);
        String encodedLogradouro = URLEncoder.encode(logradouro, StandardCharsets.UTF_8);
        
        String url = BASE_URL + "/" + uf + "/" + encodedCidade + "/" + encodedLogradouro + "/json/";
        return fazerRequisicaoHttp(url);
    }

    /**
     * Faz uma requisição HTTP GET simples
     * @param urlString URL para fazer a requisição
     * @return Resposta da API como String
     */
    private String fazerRequisicaoHttp(String urlString) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(5000); // 5 segundos
        connection.setReadTimeout(10000);   // 10 segundos
        
        int responseCode = connection.getResponseCode();
        
        if (responseCode >= 400) {
            throw new IOException("Erro HTTP: " + responseCode);
        }
        
        BufferedReader reader = new BufferedReader(
            new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)
        );
        
        StringBuilder response = new StringBuilder();
        String line;
        
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        
        reader.close();
        connection.disconnect();
        
        return response.toString();
    }

    /**
     * Valida formato básico de CEP
     * @param cep CEP a ser validado
     * @return true se o formato é válido
     */
    public boolean validarFormatoCep(String cep) {
        if (cep == null || cep.trim().isEmpty()) {
            return false;
        }
        
        // Remove hífen e verifica se tem 8 dígitos
        String cepLimpo = cep.replace("-", "");
        return cepLimpo.matches("\\d{8}");
    }

    /**
     * Verifica se a resposta JSON indica erro
     * @param jsonResponse Resposta JSON da API
     * @return true se contém erro
     */
    public boolean temErro(String jsonResponse) {
        return jsonResponse != null && jsonResponse.contains("\"erro\": true");
    }

    /**
     * Extrai valor simples do JSON (método auxiliar básico)
     * @param json String JSON
     * @param campo Nome do campo a extrair
     * @return Valor do campo ou null se não encontrado
     */
    public String extrairCampoJson(String json, String campo) {
        if (json == null || campo == null) {
            return null;
        }
        
        String pattern = "\"" + campo + "\":\\s*\"([^\"]+)\"";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = p.matcher(json);
        
        if (m.find()) {
            return m.group(1);
        }
        
        return null;
    }
}
