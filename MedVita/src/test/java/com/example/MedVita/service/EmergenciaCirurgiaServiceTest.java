/*
 * =========================================================
 * TESTES: agendamento cirúrgico integrado à agenda, validações e ordenação da fila.
 * STATUS: IMPLEMENTADO.
 * SPRINT 3: testes unitários sem contexto Spring e sem banco de dados.
 * RESPONSÁVEL: Grupo (Sprint 3)
 * =========================================================
 */
package com.example.MedVita.service;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import com.example.MedVita.models.*;
import com.example.MedVita.models.enums.*;
import com.example.MedVita.repository.*;
import com.example.MedVita.exception.*;
import com.example.MedVita.dto.*;
import com.example.MedVita.criterio.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmergenciaCirurgiaServiceTest {
    @Mock AtendimentoEmergenciaRepository emergencias;
    @Mock ProcedimentoCirurgicoRepository procedimentos;
    @Mock PacienteRepository pacientes;
    @Mock ProfissionalSaudeRepository profissionais;
    @Mock AtendimentoRepository atendimentos;
    EmergenciaCirurgiaService servico;
    Paciente paciente = new Paciente("ana@teste.com", "senha", "Ana");
    ProfissionalSaude cirurgiao = new Cirurgiao("Bia", "1", "1", "b@teste.com", "senha", "Geral");
    LocalDate data = LocalDate.now().plusDays(5);

    @BeforeEach void preparar() {
        servico = new EmergenciaCirurgiaService(emergencias, procedimentos, pacientes, profissionais,
                new AgendaService(atendimentos, procedimentos));
        ReflectionTestUtils.setField(paciente, "id", 1L);
        ReflectionTestUtils.setField(cirurgiao, "id", 2L);
    }
    void prepararCadastro() {
        when(pacientes.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionais.findById(2L)).thenReturn(Optional.of(cirurgiao));
    }
    CirurgiaRequest requisicao(Integer duracao) {
        return new CirurgiaRequest(1L, 2L, data, LocalTime.NOON, "Procedimento", TipoCirurgia.ELETIVA,
                "Jejum", SalaCirurgica.SALA_1, duracao);
    }
    ProcedimentoCirurgico reserva() {
        return new ProcedimentoCirurgico(paciente, cirurgiao, data, LocalTime.of(11, 30),
                "Procedimento", TipoCirurgia.ELETIVA, null, SalaCirurgica.SALA_1, 60);
    }
    @Test void agendaComSalaEDuracao() {
        prepararCadastro();
        when(procedimentos.save(any())).thenAnswer(invocacao -> invocacao.getArgument(0));
        var resultado = servico.agendarCirurgia(requisicao(90));
        assertEquals(SalaCirurgica.SALA_1, resultado.getSala());
        assertEquals(data.atTime(13, 30), resultado.getFim());
        assertEquals(StatusProcedimento.AGENDADO, resultado.getStatus());
    }
    @Test void recusaDuracaoAusente() {
        prepararCadastro();
        assertThrowsExactly(RegraNegocioException.class, () -> servico.agendarCirurgia(requisicao(null)));
        verify(procedimentos, never()).save(any());
    }
    @Test void cirurgiaRecusaProfissionalOcupado() {
        prepararCadastro();
        when(atendimentos.findByProfissionalIdAndDataBetween(2L, data.minusDays(1), data.plusDays(1)))
                .thenReturn(List.of(reserva()));
        assertThrowsExactly(AtendimentoIndisponivelException.class, () -> servico.agendarCirurgia(requisicao(60)));
        verify(procedimentos, never()).save(any());
    }
    @Test void cirurgiaRecusaPacienteOcupado() {
        prepararCadastro();
        when(atendimentos.findByPacienteIdAndDataBetween(1L, data.minusDays(1), data.plusDays(1)))
                .thenReturn(List.of(reserva()));
        assertThrowsExactly(AtendimentoIndisponivelException.class, () -> servico.agendarCirurgia(requisicao(60)));
        verify(procedimentos, never()).save(any());
    }
    @Test void cirurgiaRecusaSalaOcupada() {
        prepararCadastro();
        when(procedimentos.findBySalaAndDataBetween(SalaCirurgica.SALA_1, data.minusDays(1), data.plusDays(1)))
                .thenReturn(List.of(reserva()));
        assertThrowsExactly(AtendimentoIndisponivelException.class, () -> servico.agendarCirurgia(requisicao(60)));
        verify(procedimentos, never()).save(any());
    }
    @Test void cirurgiaRecusaClinico() {
        when(pacientes.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionais.findById(2L)).thenReturn(Optional.of(new MedicoClinicoGeral("João", "2", "1", "j@teste.com", "senha")));
        assertThrowsExactly(ProfissionalIncompativelException.class, () -> servico.agendarCirurgia(requisicao(60)));
    }
    @Test void filaAplicaOrdenacaoEStatusPadrao() {
        var baixa = new AtendimentoEmergencia(paciente, "Dor", Prioridade.BAIXA);
        var critica = new AtendimentoEmergencia(paciente, "Dor", Prioridade.CRITICA);
        ReflectionTestUtils.setField(baixa, "horario", LocalTime.of(8, 0));
        ReflectionTestUtils.setField(critica, "horario", LocalTime.of(9, 0));
        when(emergencias.findByStatus(StatusEmergencia.AGUARDANDO_AVALIACAO)).thenReturn(List.of(baixa, critica));
        assertEquals(List.of(critica, baixa), servico.filaEmergencia(null, OrdemEmergencia.PRIORIDADE));
        assertEquals(List.of(baixa, critica), servico.filaEmergencia(null, OrdemEmergencia.CHEGADA));
    }
}
