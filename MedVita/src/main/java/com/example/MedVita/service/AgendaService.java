/*
 * =========================================================
 * STATUS: IMPLEMENTADO.
 * SPRINT 3: Centraliza disponibilidade de profissional, paciente e sala por intervalos semiabertos.
 * RESPONSÁVEL: Grupo (Sprint 3)
 * =========================================================
 */
package com.example.MedVita.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collection;
import java.util.function.Predicate;
import org.springframework.stereotype.Service;
import com.example.MedVita.exception.AtendimentoIndisponivelException;
import com.example.MedVita.models.Atendimento;
import com.example.MedVita.models.ProcedimentoCirurgico;
import com.example.MedVita.repository.AtendimentoRepository;
import com.example.MedVita.repository.ProcedimentoCirurgicoRepository;

@Service
public class AgendaService {
    private final AtendimentoRepository atendimentoRepository;
    private final ProcedimentoCirurgicoRepository procedimentoRepository;

    public AgendaService(AtendimentoRepository atendimentoRepository,
            ProcedimentoCirurgicoRepository procedimentoRepository) {
        this.atendimentoRepository = atendimentoRepository;
        this.procedimentoRepository = procedimentoRepository;
    }

    public void verificarDisponibilidade(Atendimento novo) {
        if (!novo.ocupaAgenda()) return;
        LocalDate inicio = novo.getData().minusDays(1);
        LocalDate fim = novo.getData().plusDays(1);
        if (novo.getProfissional() != null) {
            exigirLivre(atendimentoRepository.findByProfissionalIdAndDataBetween(
                    novo.getProfissional().getId(), inicio, fim), novo::conflitaCom,
                    "O profissional já tem atendimento neste horário");
        }
        exigirLivre(atendimentoRepository.findByPacienteIdAndDataBetween(
                novo.getPaciente().getId(), inicio, fim), novo::conflitaCom,
                "O paciente já tem um atendimento neste horário");
    }

    public void verificarSalaLivre(ProcedimentoCirurgico novo) {
        exigirLivre(procedimentoRepository.findBySalaAndDataBetween(novo.getSala(),
                novo.getData().minusDays(1), novo.getData().plusDays(1)), novo::conflitaCom,
                "A " + novo.getSala().getDescricao() + " já está reservada neste período");
    }

    public boolean profissionalLivre(Long profissionalId, LocalDate data, LocalTime horario, int duracaoMinutos) {
        LocalDateTime inicio = LocalDateTime.of(data, horario);
        LocalDateTime fim = inicio.plusMinutes(duracaoMinutos);
        return atendimentoRepository.findByProfissionalIdAndDataBetween(profissionalId,
                data.minusDays(1), data.plusDays(1)).stream()
                .noneMatch(atendimento -> atendimento.ocupaAgenda()
                        && inicio.isBefore(atendimento.getFim()) && atendimento.getInicio().isBefore(fim));
    }

    private <T> void exigirLivre(Collection<T> candidatos, Predicate<T> conflito, String mensagem) {
        if (candidatos.stream().anyMatch(conflito)) {
            throw new AtendimentoIndisponivelException(mensagem);
        }
    }
}
