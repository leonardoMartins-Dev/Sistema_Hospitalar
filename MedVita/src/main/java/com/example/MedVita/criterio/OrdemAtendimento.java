/*
 * =========================================================
 * STATUS: IMPLEMENTADO.
 * SPRINT 3: Estratégias de ordenação por data, paciente e profissional.
 * RESPONSÁVEL: Grupo (Sprint 3)
 * =========================================================
 */
package com.example.MedVita.criterio;

import java.util.Comparator;
import com.example.MedVita.models.Atendimento;

public enum OrdemAtendimento {
    DATA(Comparator.comparing(Atendimento::getInicio)),
    DATA_DESC(Comparator.comparing(Atendimento::getInicio).reversed()),
    PACIENTE(Comparator.comparing(atendimento -> atendimento.getPaciente().getNome(),
            String.CASE_INSENSITIVE_ORDER)),
    PROFISSIONAL(Comparator.comparing(atendimento -> atendimento.getProfissional() == null
            ? null : atendimento.getProfissional().getNome(), Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));

    private final Comparator<Atendimento> comparador;

    OrdemAtendimento(Comparator<Atendimento> comparador) { this.comparador = comparador; }

    public Comparator<Atendimento> comparador() { return comparador; }
}
