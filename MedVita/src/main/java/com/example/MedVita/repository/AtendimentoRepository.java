package com.example.MedVita.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.MedVita.models.Atendimento;

/*
 * SPRINT 3: Busca candidatos em janela de datas para conflitos por sobreposição.
 * RESPONSÁVEL: Grupo (Sprint 3)
 *
 * =========================================================
 * REPOSITÓRIO DE ATENDIMENTOS  (antigo ConsultaRepository)
 * =========================================================
 *
 * STATUS: IMPLEMENTADO.
 * RESPONSÁVEL: João Pedro (Sprint 2)
 *
 * O QUE VAI SER
 * Uma interface, igual ao PacienteRepository, que enxerga as quatro
 * modalidades (a tabela é uma só, "atendimentos"). O findById já devolve a
 * subclasse certa: o Hibernate lê a coluna "tipo" e cria uma ConsultaRotina,
 * uma AtendimentoEmergencia etc., sem este repositório conhecer essas classes.
 *
 *   interface AtendimentoRepository extends JpaRepository<Atendimento, Long>
 *
 * Vai para a main LOGO NO COMEÇO, junto com a classe Atendimento: o
 * HistoricoMedicoService (Henrique) usa o findByPacienteId... daqui.
 *
 * MÉTODOS A MAIS
 *   List<Atendimento> findByPacienteIdOrderByDataDescHorarioDesc(Long pacienteId)
 *       -> atendimentos do paciente (tela paciente/consultas e histórico)
 *
 *   List<Atendimento> findByProfissionalIdAndDataOrderByHorario(Long profissionalId, LocalDate data)
 *       -> agenda do médico no dia (tela medico/consultas)
 *
 *   List<Atendimento> findByProfissionalIdAndDataAndHorario(Long profissionalId,
 *                                                           LocalDate data, LocalTime horario)
 *       -> consulta legada de inícios idênticos; não é usada para disponibilidade.
 *
 *   findByProfissionalIdAndDataBetween / findByPacienteIdAndDataBetween
 *       -> AgendaService consulta o dia anterior até o seguinte e aplica conflitaCom.
 *          Cada modalidade fornece duração e ocupaAgenda, sem SQL com status na mão.
 *
 * Emergência e cirurgia têm repositórios próprios (Leonardo Gonzaga):
 * AtendimentoEmergenciaRepository e ProcedimentoCirurgicoRepository.
 */

public interface AtendimentoRepository extends JpaRepository<Atendimento, Long> {

    List<Atendimento> findByPacienteIdOrderByDataDescHorarioDesc(Long pacienteId);

    List<Atendimento> findByProfissionalIdAndDataOrderByHorario(Long profissionalId, LocalDate data);

    List<Atendimento> findByProfissionalIdAndDataAndHorario(Long profissionalId, LocalDate data,
            LocalTime horario);
    List<Atendimento> findByProfissionalIdAndDataBetween(Long profissionalId, LocalDate inicio, LocalDate fim);

    List<Atendimento> findByPacienteIdAndDataBetween(Long pacienteId, LocalDate inicio, LocalDate fim);
}
