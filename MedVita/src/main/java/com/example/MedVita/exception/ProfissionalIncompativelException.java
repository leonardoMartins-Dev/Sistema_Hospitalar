/*
 * =========================================================
 * STATUS: IMPLEMENTADO.
 * SPRINT 3: Profissional sem habilitação para a modalidade ou especialidade.
 * RESPONSÁVEL: Grupo (Sprint 3)
 * =========================================================
 */
package com.example.MedVita.exception;

public class ProfissionalIncompativelException extends RegraNegocioException {
    public ProfissionalIncompativelException(String mensagem) {
        super(mensagem);
    }
}
