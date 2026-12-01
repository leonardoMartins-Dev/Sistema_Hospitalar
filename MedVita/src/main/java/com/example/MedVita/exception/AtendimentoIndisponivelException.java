/*
 * =========================================================
 * STATUS: IMPLEMENTADO.
 * SPRINT 3: Conflito de agenda do profissional, paciente ou sala.
 * RESPONSÁVEL: Grupo (Sprint 3)
 * =========================================================
 */
package com.example.MedVita.exception;

public class AtendimentoIndisponivelException extends RegraNegocioException {
    public AtendimentoIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
