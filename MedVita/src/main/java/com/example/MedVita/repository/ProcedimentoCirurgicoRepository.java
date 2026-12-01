package com.example.MedVita.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.MedVita.models.ProcedimentoCirurgico;
import com.example.MedVita.models.enums.SalaCirurgica;

/*
 * SPRINT 3: Busca reservas da sala em janela que inclui cirurgias atravessando a meia-noite.
 * RESPONSÁVEL: Grupo (Sprint 3)
 *
 * =========================================================
 * REPOSITÓRIO DE PROCEDIMENTOS CIRÚRGICOS
 * =========================================================
 *
 * STATUS: IMPLEMENTADO.
 * RESPONSÁVEL: Leonardo Gonzaga (Sprint 2)
 *
 * Repositório de subclasse, igual ao AtendimentoEmergenciaRepository: busca
 * só as linhas com tipo = 'CIRURGIA' da tabela "atendimentos".
 *
 * MÉTODOS A MAIS
 *   findByProfissionalIdOrderByDataDescHorarioDesc(cirurgiaoId)
 *       -> procedimentos de um cirurgião (GET /consultas/procedimentos?cirurgiaoId=)
 *
 *   findByProfissionalIdAndDataAndHorario(cirurgiaoId, data, horario)
 *       -> consulta legada de inícios idênticos; não é usada para disponibilidade.
 *
 *   findBySalaAndDataBetween(sala, inicio, fim)
 *       -> reservas candidatas para AgendaService verificar intervalos sobrepostos.
 *          Profissional e paciente são conferidos pelo AtendimentoRepository.
 *          O índice existente protege apenas inícios idênticos do profissional.
 */
public interface ProcedimentoCirurgicoRepository extends JpaRepository<ProcedimentoCirurgico, Long> {

    List<ProcedimentoCirurgico> findByProfissionalIdOrderByDataDescHorarioDesc(Long cirurgiaoId);

    List<ProcedimentoCirurgico> findByProfissionalIdAndDataAndHorario(Long cirurgiaoId,
            LocalDate data, LocalTime horario);

    List<ProcedimentoCirurgico> findBySalaAndDataBetween(SalaCirurgica sala, LocalDate inicio, LocalDate fim);
}
