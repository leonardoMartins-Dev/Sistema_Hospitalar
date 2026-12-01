/*
 * =========================================================
 * STATUS: IMPLEMENTADO.
 * SPRINT 3: Critérios combináveis de pesquisa sem ramificações por classe concreta.
 * RESPONSÁVEL: Grupo (Sprint 3)
 * =========================================================
 */
package com.example.MedVita.criterio;

import java.time.LocalDate;
import java.util.function.Predicate;
import com.example.MedVita.models.Atendimento;
import com.example.MedVita.models.enums.TipoAtendimento;

public final class CriteriosAtendimento {
    private CriteriosAtendimento() {}

    public static Predicate<Atendimento> todos() { return atendimento -> true; }

    public static Predicate<Atendimento> doPaciente(Long id) {
        return id == null ? todos() : atendimento -> atendimento.getPaciente() != null
                && id.equals(atendimento.getPaciente().getId());
    }

    public static Predicate<Atendimento> doProfissional(Long id) {
        return id == null ? todos() : atendimento -> atendimento.getProfissional() != null
                && id.equals(atendimento.getProfissional().getId());
    }

    public static Predicate<Atendimento> daModalidade(TipoAtendimento tipo) {
        return tipo == null ? todos() : atendimento -> atendimento.getTipo() == tipo;
    }

    public static Predicate<Atendimento> naSituacao(String nomeStatus) {
        return nomeStatus == null || nomeStatus.isBlank() ? todos() : atendimento -> atendimento.getStatus().name().equals(nomeStatus);
    }

    public static Predicate<Atendimento> noPeriodo(LocalDate inicio, LocalDate fim) {
        return atendimento -> (inicio == null || !atendimento.getData().isBefore(inicio))
                && (fim == null || !atendimento.getData().isAfter(fim));
    }

    public static Predicate<Atendimento> apenasConsultas() {
        return daModalidade(TipoAtendimento.ROTINA).or(daModalidade(TipoAtendimento.ESPECIALIZADA));
    }

    public static Predicate<Atendimento> concluidos() { return Atendimento::isConcluido; }
}
