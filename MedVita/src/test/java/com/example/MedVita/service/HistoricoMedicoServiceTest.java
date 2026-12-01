/*
 * =========================================================
 * TESTES: histórico polimórfico de concluídos e bloqueio de paciente inexistente.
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
class HistoricoMedicoServiceTest {
    @Mock PacienteRepository pacientes;
    @Mock PacienteService pacienteService;
    @Mock AtendimentoRepository atendimentos;
    @Mock InternacaoRepository internacoes;
    HistoricoMedicoService servico;
    @BeforeEach void preparar() { servico = new HistoricoMedicoService(pacientes, pacienteService, atendimentos, internacoes); }
    @Test void historicoIncluiApenasConcluidosETodasInternacoes() {
        var paciente = new Paciente("ana@teste.com", "senha", "Ana");
        var medico = new MedicoClinicoGeral("João", "1", "1", "j@teste.com", "senha");
        var data = LocalDate.now().plusDays(5);
        var consulta = new ConsultaRotina(paciente, medico, data, LocalTime.NOON, "Revisão");
        consulta.confirmar(); consulta.iniciar(); consulta.concluir("Revisado");
        var pendente = new ConsultaRotina(paciente, medico, data, LocalTime.of(14, 0), "Revisão");
        var emergencia = new AtendimentoEmergencia(paciente, "Dor", Prioridade.ALTA);
        emergencia.atribuirProfissional(medico); emergencia.iniciar(); emergencia.concluir("Revisado");
        var cirurgiao = new Cirurgiao("Bia", "3", "1", "b@teste.com", "senha", "Geral");
        var cirurgia = new ProcedimentoCirurgico(paciente, cirurgiao, data, LocalTime.NOON,
                "Procedimento", TipoCirurgia.ELETIVA, null, SalaCirurgica.SALA_1, 60);
        cirurgia.iniciar(); cirurgia.concluir("Concluído");
        var internacao = new Internacao(paciente, medico, new Quarto("101", 1, 1, TipoQuarto.UTI), data, null, null);
        when(pacientes.findById(1L)).thenReturn(Optional.of(paciente));
        when(atendimentos.findByPacienteIdOrderByDataDescHorarioDesc(1L)).thenReturn(List.of(consulta, pendente, emergencia, cirurgia));
        when(internacoes.findByPacienteIdOrderByDataEntradaDesc(1L)).thenReturn(List.of(internacao));
        var resultado = servico.doPaciente(1L);
        assertEquals(List.of(consulta, emergencia, cirurgia), resultado.getAtendimentos());
        assertEquals(List.of(internacao), resultado.getInternacoes());
        assertSame(paciente, resultado.getPaciente());
    }
    @Test void pacienteInexistenteNaoTemHistorico() {
        assertThrowsExactly(RecursoNaoEncontradoException.class, () -> servico.doPaciente(9L));
        verifyNoInteractions(atendimentos, internacoes);
    }
    @Test void pacienteLogadoNaoEncontradoBloqueiaHistorico() {
        assertThrowsExactly(RecursoNaoEncontradoException.class, () -> servico.doPacienteLogado("ausente@teste.com"));
    }
}
