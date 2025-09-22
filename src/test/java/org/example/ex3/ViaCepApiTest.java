package org.example.ex3;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

import io.restassured.RestAssured;
import java.io.IOException;

/**
 * Testes para API ViaCEP - Versão Simplificada
 *
 * Técnicas aplicadas:
 * 1. Partição de Equivalência
 * 2. Análise de Valor Limite
 * 3. Tabela de Decisão
 * 4. Testes de Robustez
 */
public class ViaCepApiTest {

    private ViaCepService viaCepService;
    private static final String BASE_URL = "https://viacep.com.br/ws";

    @BeforeEach
    void setUp() {
        viaCepService = new ViaCepService();
        RestAssured.baseURI = BASE_URL;
    }

    // ===========================================
    // 1. TESTES PARA CONSULTA POR CEP
    // ===========================================

    @Test
    @DisplayName("CEP válido deve retornar dados corretos")
    void testCepValidoRetornaDados() {
        // Partição de equivalência: CEP válido e existente
        given()
                .when()
                .get("/01310100/json/") // Av. Paulista, São Paulo
                .then()
                .statusCode(200)
                .body("cep", equalTo("01310-100"))
                .body("uf", equalTo("SP"))
                .body("localidade", equalTo("São Paulo"))
                .body("logradouro", containsString("Avenida Paulista"));
    }

    @Test
    @DisplayName("CEP válido mas inexistente deve retornar erro")
    void testCepValidoMasInexistente() {
        // Partição de equivalência: CEP com formato válido mas inexistente
        given()
                .when()
                .get("/00000000/json/")
                .then()
                .statusCode(200)
                .body("erro", equalTo(true));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "abcdefgh",     // CEP com letras
            "1234567",      // CEP com poucos dígitos
            "123456789",    // CEP com muitos dígitos
            "12345-",       // CEP incompleto
            "12.345-678",   // CEP com formatação incorreta
            "12345 678"     // CEP com espaço
    })
    @DisplayName("CEPs com formato inválido devem retornar erro 400")
    void testCepsFormatoInvalido(String cepInvalido) {
        // Análise de valor limite: formatos inválidos
        given()
                .when()
                .get("/" + cepInvalido + "/json/")
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("CEP no limite inferior válido")
    void testCepLimiteInferior() {
        // Análise de valor limite: menor CEP teoricamente válido
        given()
                .when()
                .get("/00000001/json/")
                .then()
                .statusCode(200)
                .body("erro", equalTo(true)); // Provavelmente não existe
    }

    @Test
    @DisplayName("CEP no limite superior válido")
    void testCepLimiteSuperior() {
        // Análise de valor limite: maior CEP teoricamente válido
        given()
                .when()
                .get("/99999999/json/")
                .then()
                .statusCode(200)
                .body("erro", equalTo(true)); // Provavelmente não existe
    }

    // ===========================================
    // 2. TESTES PARA CONSULTA POR ENDEREÇO
    // ===========================================

    @Test
    @DisplayName("Consulta por endereço válido deve retornar resultados")
    void testConsultaPorEnderecoValido() {
        given()
                .when()
                .get("/SP/Sao Paulo/Avenida Paulista/json/")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("[0].uf", equalTo("SP"))
                .body("[0].localidade", equalTo("São Paulo"));
    }

    @ParameterizedTest
    @CsvSource({
            "SP, São Paulo, Avenida Paulista",      // Cidade com acentuação
            "SP, Sao Paulo, Avenida Paulista",      // Cidade sem acentuação
            "RJ, Rio de Janeiro, Copacabana",       // Estado diferente
            "MG, Belo Horizonte, Avenida Afonso Pena"
    })
    @DisplayName("Diferentes combinações de UF, cidade e logradouro")
    void testDiferentesCombinacoes(String uf, String cidade, String logradouro) {
        given()
                .when()
                .get("/" + uf + "/" + cidade.replace(" ", "%20") + "/" + logradouro.replace(" ", "%20") + "/json/")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(0));
    }

    // ===========================================
    // 3. TABELA DE DECISÃO - TESTES DE ROBUSTEZ
    // ===========================================

    @Test
    @DisplayName("UF inválida deve retornar erro 400")
    void testUfInvalida() {
        // Tabela de decisão: UF inválida
        given()
                .when()
                .get("/XX/Sao Paulo/Avenida Paulista/json/")
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("Cidade inexistente deve retornar array vazio ou erro")
    void testCidadeInexistente() {
        // Tabela de decisão: Cidade inexistente
        given()
                .when()
                .get("/SP/CidadeQueNaoExiste123/Rua Qualquer/json/")
                .then()
                .statusCode(200)
                .body("size()", equalTo(0));
    }

    @Test
    @DisplayName("Logradouro inexistente deve retornar array vazio")
    void testLogradouroInexistente() {
        // Tabela de decisão: Logradouro inexistente
        given()
                .when()
                .get("/SP/Sao Paulo/RuaQueNaoExisteEmLugarNenhum123/json/")
                .then()
                .statusCode(200)
                .body("size()", equalTo(0));
    }

    // ===========================================
    // 4. TESTES DE PERFORMANCE E TIMEOUT
    // ===========================================

    @Test
    @DisplayName("API deve responder em tempo hábil (< 5 segundos)")
    void testTempoResposta() {
        given()
                .when()
                .get("/01310100/json/")
                .then()
                .statusCode(200)
                .time(lessThan(5000L)); // 5 segundos
    }

    // ===========================================
    // 5. TESTES DE VALIDAÇÃO LOCAL
    // ===========================================

    @ParameterizedTest
    @CsvSource({
            "01310-100, true",      // CEP válido com hífen
            "01310100, true",       // CEP válido sem hífen
            "abcde-fgh, false",     // CEP com letras
            "12345-67, false",      // CEP com poucos dígitos
            "'', false"             // CEP vazio
    })
    @DisplayName("Validação de formato de CEP")
    void testValidacaoFormatoCep(String cep, boolean esperado) {
        boolean resultado = viaCepService.validarFormatoCep(cep);
        assertEquals(esperado, resultado);
    }

    @Test
    @DisplayName("Validação CEP null deve retornar false")
    void testValidacaoCepNull() {
        boolean resultado = viaCepService.validarFormatoCep(null);
        assertFalse(resultado);
    }

    @Test
    @DisplayName("Teste do serviço - consulta CEP válido")
    void testServicoConsultaCepValido() throws IOException {
        String response = viaCepService.consultarCepJson("01310100");

        assertNotNull(response);
        assertFalse(response.isEmpty());
        assertTrue(response.contains("01310-100"));
        assertTrue(response.contains("SP"));
        assertFalse(viaCepService.temErro(response));
    }

    @Test
    @DisplayName("Teste do serviço - consulta CEP inexistente")
    void testServicoConsultaCepInexistente() throws IOException {
        String response = viaCepService.consultarCepJson("00000000");

        assertNotNull(response);
        assertTrue(viaCepService.temErro(response));
    }

    @Test
    @DisplayName("Teste de extração de campo do JSON")
    void testExtracaoCampoJson() {
        String json = "{\"cep\":\"01310-100\",\"uf\":\"SP\",\"localidade\":\"São Paulo\"}";

        assertEquals("01310-100", viaCepService.extrairCampoJson(json, "cep"));
        assertEquals("SP", viaCepService.extrairCampoJson(json, "uf"));
        assertEquals("São Paulo", viaCepService.extrairCampoJson(json, "localidade"));
        assertNull(viaCepService.extrairCampoJson(json, "campo_inexistente"));
    }
}