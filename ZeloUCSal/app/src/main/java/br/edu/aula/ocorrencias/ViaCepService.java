package br.edu.aula.ocorrencias;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class ViaCepService {

    private static final String URL_BASE = "https://viacep.com.br/ws/";

    public static class CepException extends Exception {
        public CepException(String mensagem) {
            super(mensagem);
        }
    }

    public static Endereco buscarEndereco(String cep)
            throws IOException, JSONException, CepException {
        URL url = new URL(URL_BASE + cep + "/json/");
        HttpURLConnection conexao = (HttpURLConnection) url.openConnection();
        try {
            conexao.setRequestMethod("GET");
            conexao.setRequestProperty("Accept", "application/json");
            conexao.setConnectTimeout(10000);
            conexao.setReadTimeout(10000);

            int status = conexao.getResponseCode();
            if (status == HttpURLConnection.HTTP_BAD_REQUEST) {
                throw new CepException("CEP em formato inválido");
            }
            if (status != HttpURLConnection.HTTP_OK) {
                throw new CepException("Erro no servidor (código " + status + ")");
            }

            String corpo = lerCorpo(conexao.getInputStream());
            JSONObject json = new JSONObject(corpo);
            if (json.has("erro")) {
                throw new CepException("CEP não encontrado");
            }

            return new Endereco(
                    json.optString("cep"),
                    json.optString("logradouro"),
                    json.optString("bairro"),
                    json.optString("localidade"),
                    json.optString("uf"));
        } finally {
            conexao.disconnect();
        }
    }

    private static String lerCorpo(InputStream entrada) throws IOException {
        StringBuilder texto = new StringBuilder();
        try (BufferedReader leitor = new BufferedReader(
                new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                texto.append(linha);
            }
        }
        return texto.toString();
    }
}
