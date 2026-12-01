/*
 * =========================================================
 * TESTES: predicados compostos e comparadores de atendimentos, emergências e quartos.
 * STATUS: IMPLEMENTADO.
 * SPRINT 3: testes unitários sem contexto Spring e sem banco de dados.
 * RESPONSÁVEL: Grupo (Sprint 3)
 * =========================================================
 */
package com.example.MedVita.criterio;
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

class CriteriosAtendimentoTest {
    LocalDate data = LocalDate.now().plusDays(5);
    Paciente ana = new Paciente("ana@teste.com", "senha", "Ana");
    ProfissionalSaude medico = new MedicoClinicoGeral("João", "1", "1", "j@teste.com", "senha");
    ConsultaRotina consulta = new ConsultaRotina(ana, medico, data, LocalTime.NOON, "Revisão");

    @Test void combinaPacienteProfissionalModalidadeSituacaoEPeriodo() {
        ReflectionTestUtils.setField(ana, "id", 1L);
        ReflectionTestUtils.setField(medico, "id", 2L);
        var criterio = CriteriosAtendimento.doPaciente(1L).and(CriteriosAtendimento.doProfissional(2L))
                .and(CriteriosAtendimento.daModalidade(TipoAtendimento.ROTINA))
                .and(CriteriosAtendimento.naSituacao("AGENDADA"))
                .and(CriteriosAtendimento.noPeriodo(data, data));
        assertTrue(criterio.test(consulta));
        consulta.cancelar();
        assertFalse(criterio.test(consulta));
        assertFalse(CriteriosAtendimento.doPaciente(9L).test(consulta));
        assertFalse(CriteriosAtendimento.doProfissional(9L).test(consulta));
        assertFalse(CriteriosAtendimento.daModalidade(TipoAtendimento.CIRURGIA).test(consulta));
    }
    @Test void argumentosNulosNaoRestringemEPeriodoPodeSerAberto() {
        assertTrue(CriteriosAtendimento.todos().and(CriteriosAtendimento.doPaciente(null))
                .and(CriteriosAtendimento.doProfissional(null)).and(CriteriosAtendimento.daModalidade(null))
                .and(CriteriosAtendimento.naSituacao(null)).and(CriteriosAtendimento.noPeriodo(null, null)).test(consulta));
        assertTrue(CriteriosAtendimento.noPeriodo(null, data).test(consulta));
        assertTrue(CriteriosAtendimento.noPeriodo(data, null).test(consulta));
        assertFalse(CriteriosAtendimento.noPeriodo(null, data.minusDays(1)).test(consulta));
        assertFalse(CriteriosAtendimento.noPeriodo(data.plusDays(1), null).test(consulta));
    }
    @Test void filtraConsultasConcluidas() {
        assertFalse(CriteriosAtendimento.concluidos().test(consulta));
        consulta.confirmar(); consulta.iniciar(); consulta.concluir("Revisado");
        assertTrue(CriteriosAtendimento.apenasConsultas().and(CriteriosAtendimento.concluidos()).test(consulta));
        assertFalse(CriteriosAtendimento.apenasConsultas().test(new AtendimentoEmergencia(ana, "Dor", Prioridade.ALTA)));
    }
    @Test void ordenaPorDataNomeENulosNoFinal() {
        var bia = new Paciente("bia@teste.com", "senha", "Bia");
        var anterior = new ConsultaRotina(bia, medico, data.minusDays(1), LocalTime.NOON, "Revisão");
        var emergencia = new AtendimentoEmergencia(ana, "Dor", Prioridade.ALTA);
        var lista = List.<Atendimento>of(consulta, anterior);
        assertEquals(List.of(anterior, consulta), lista.stream().sorted(OrdemAtendimento.DATA.comparador()).toList());
        assertEquals(lista, lista.stream().sorted(OrdemAtendimento.DATA_DESC.comparador()).toList());
        assertEquals(lista, List.<Atendimento>of(anterior, consulta).stream().sorted(OrdemAtendimento.PACIENTE.comparador()).toList());
        assertEquals(List.of(consulta, emergencia), List.<Atendimento>of(emergencia, consulta).stream().sorted(OrdemAtendimento.PROFISSIONAL.comparador()).toList());
    }
    @Test void emergenciaPriorizaGravidadeEDesempataPelaChegada() {
        var baixa = new AtendimentoEmergencia(ana, "Dor", Prioridade.BAIXA);
        var critica = new AtendimentoEmergencia(ana, "Dor", Prioridade.CRITICA);
        var criticaAnterior = new AtendimentoEmergencia(ana, "Dor", Prioridade.CRITICA);
        ReflectionTestUtils.setField(baixa, "horario", LocalTime.of(8, 0));
        ReflectionTestUtils.setField(criticaAnterior, "horario", LocalTime.of(9, 0));
        ReflectionTestUtils.setField(critica, "horario", LocalTime.of(10, 0));
        var lista = List.of(baixa, critica, criticaAnterior);
        assertEquals(List.of(criticaAnterior, critica, baixa), lista.stream().sorted(OrdemEmergencia.PRIORIDADE.comparador()).toList());
        assertEquals(List.of(baixa, criticaAnterior, critica), lista.stream().sorted(OrdemEmergencia.CHEGADA.comparador()).toList());
    }
    @Test void criteriosDeQuartoConsideramVagasETipo() {
        var quarto = new Quarto("101", 1, 1, TipoQuarto.APARTAMENTO);
        assertTrue(CriteriosQuarto.todos().and(CriteriosQuarto.doTipo(null)).and(CriteriosQuarto.disponiveis()).test(quarto));
        assertFalse(CriteriosQuarto.doTipo(TipoQuarto.UTI).test(quarto));
        quarto.ocupar();
        assertTrue(CriteriosQuarto.ocupados().and(CriteriosQuarto.doTipo(TipoQuarto.APARTAMENTO)).test(quarto));
        assertFalse(CriteriosQuarto.disponiveis().test(quarto));
    }
}
