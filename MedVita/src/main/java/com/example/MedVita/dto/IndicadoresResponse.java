/*
 * =========================================================
 * STATUS: IMPLEMENTADO.
 * SPRINT 3: Resposta dos indicadores do período e da ocupação atual.
 * RESPONSÁVEL: Grupo (Sprint 3)
 * =========================================================
 */
package com.example.MedVita.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record IndicadoresResponse(LocalDate dataInicio, LocalDate dataFim, long consultasRealizadas,
        Map<String, Long> atendimentosPorModalidade,
        List<IndicadorProfissional> atendimentosPorProfissional, IndicadorQuartos quartos) {

    public record IndicadorProfissional(Long profissionalId, String nome, String areaAtuacao, long quantidade) {}

    public record IndicadorQuartos(long totalQuartos, long quartosDisponiveis, long quartosOcupados,
            long leitosOcupados, long leitosTotais) {}
}
