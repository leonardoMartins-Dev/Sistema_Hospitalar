/*
 * =========================================================
 * STATUS: IMPLEMENTADO.
 * SPRINT 3: Impedimento de ocupação de quarto lotado.
 * RESPONSÁVEL: Grupo (Sprint 3)
 * =========================================================
 */
package com.example.MedVita.exception;

public class QuartoSemVagasException extends RegraNegocioException {
    public QuartoSemVagasException(String mensagem) {
        super(mensagem);
    }
}
