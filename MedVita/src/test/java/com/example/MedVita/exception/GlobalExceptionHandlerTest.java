/*
 * =========================================================
 * TESTES: respostas HTTP 409/422/409 e corpo padronizado das exceções específicas.
 * STATUS: IMPLEMENTADO.
 * SPRINT 3: testes unitários sem contexto Spring e sem banco de dados.
 * RESPONSÁVEL: Grupo (Sprint 3)
 * =========================================================
 */
package com.example.MedVita.exception;

import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler tratador = new GlobalExceptionHandler();

    private void conferir(ResponseEntity<Object> resposta, int codigo, String mensagem) {
        assertEquals(codigo, resposta.getStatusCode().value());
        var corpo = assertInstanceOf(Map.class, resposta.getBody());
        assertEquals(2, corpo.size());
        assertEquals(mensagem, corpo.get("message"));
        assertInstanceOf(LocalDateTime.class, corpo.get("timestamp"));
    }
    @Test void atendimentoIndisponivelRetorna409() {
        conferir(tratador.tratarAtendimentoIndisponivel(new AtendimentoIndisponivelException("Agenda ocupada")), 409, "Agenda ocupada");
    }
    @Test void profissionalIncompativelRetorna422() {
        conferir(tratador.tratarProfissionalIncompativel(new ProfissionalIncompativelException("Incompatível")), 422, "Incompatível");
    }
    @Test void quartoSemVagasRetorna409() {
        conferir(tratador.tratarQuartoSemVagas(new QuartoSemVagasException("Quarto lotado")), 409, "Quarto lotado");
    }
}
