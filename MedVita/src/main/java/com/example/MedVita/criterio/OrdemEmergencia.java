/*
 * =========================================================
 * STATUS: IMPLEMENTADO.
 * SPRINT 3: Fila por gravidade com desempate por chegada ou apenas por chegada.
 * RESPONSÁVEL: Grupo (Sprint 3)
 * =========================================================
 */
package com.example.MedVita.criterio;

import java.util.Comparator;
import com.example.MedVita.models.AtendimentoEmergencia;

public enum OrdemEmergencia {
    PRIORIDADE(Comparator.comparing(AtendimentoEmergencia::getPrioridade).reversed()
            .thenComparing(AtendimentoEmergencia::getInicio)),
    CHEGADA(Comparator.comparing(AtendimentoEmergencia::getInicio));

    private final Comparator<AtendimentoEmergencia> comparador;

    OrdemEmergencia(Comparator<AtendimentoEmergencia> comparador) { this.comparador = comparador; }

    public Comparator<AtendimentoEmergencia> comparador() { return comparador; }
}
