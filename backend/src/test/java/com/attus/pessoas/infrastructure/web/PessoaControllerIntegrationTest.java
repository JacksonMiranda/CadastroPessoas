package com.attus.pessoas.infrastructure.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class PessoaControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveExecutarFluxoCompletoDePessoa() throws Exception {
        String token = login();
        String cpf = cpfValidoUnico();

        String created = mockMvc.perform(post("/api/pessoas")
                .header(HttpHeaders.AUTHORIZATION, bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(createPayload(cpf)))
                .andExpect(status().isCreated())
                .andExpect(header().exists(CorrelationIdFilter.HEADER_NAME))
                .andExpect(jsonPath("$.cpf").value(cpf))
                .andExpect(jsonPath("$.status").value("ATIVO"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String id = objectMapper.readTree(created).get("id").asText();

        mockMvc.perform(get("/api/pessoas/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enderecos[0].principal").value(true));

        mockMvc.perform(put("/api/pessoas/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(updatePayload()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Joao Atualizado"))
                .andExpect(jsonPath("$.cpf").value(cpf));

        mockMvc.perform(delete("/api/pessoas/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isUnprocessableEntity());

        mockMvc.perform(patch("/api/pessoas/{id}/status", id)
                .header(HttpHeaders.AUTHORIZATION, bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"INATIVO\",\"motivo\":\"Cadastro duplicado no teste\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INATIVO"));

        mockMvc.perform(delete("/api/pessoas/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveBloquearCriacaoComCpfInvalido() throws Exception {
        String token = login();

        mockMvc.perform(post("/api/pessoas")
                .header(HttpHeaders.AUTHORIZATION, bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(createPayload("11111111111")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields[0].field").value("cpf"));
    }

    @Test
        void deveListarPessoasCadastradas() throws Exception {
        String token = login();
                mockMvc.perform(post("/api/pessoas")
                                .header(HttpHeaders.AUTHORIZATION, bearer(token))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createPayload("12345678909")))
                                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/pessoas")
                .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].nome").value("Joao Silva"));
    }

    private String login() throws Exception {
        String response = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode json = objectMapper.readTree(response);
        return json.get("token").asText();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private String cpfValidoUnico() {
        return "39053344705";
    }

    private String createPayload(String cpf) {
        return """
                {
                  "nome": "Joao Silva",
                  "cpf": "%s",
                  "email": "joao.silva@example.com",
                  "dataNascimento": "1991-01-10",
                  "enderecos": [
                    {
                      "cep": "01001000",
                      "logradouro": "Praca da Se",
                      "numero": "100",
                      "bairro": "Se",
                      "cidade": "Sao Paulo",
                      "uf": "SP",
                      "principal": true
                    }
                  ]
                }
                """.formatted(cpf);
    }

    private String updatePayload() {
        return """
                {
                  "nome": "Joao Atualizado",
                  "email": "joao.atualizado@example.com",
                  "dataNascimento": "1991-01-10",
                  "enderecos": [
                    {
                      "cep": "20040002",
                      "logradouro": "Rua da Assembleia",
                      "numero": "10",
                      "bairro": "Centro",
                      "cidade": "Rio de Janeiro",
                      "uf": "RJ",
                      "principal": true
                    }
                  ]
                }
                """;
    }
}
