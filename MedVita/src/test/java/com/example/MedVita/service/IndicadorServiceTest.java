/*
 * =========================================================
 * TESTES: contagens por período, zeros, agrupamento por profissional e ocupação atual.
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
class IndicadorServiceTest {
    @Mock AtendimentoRepository atendimentos;
    @Mock QuartoRepository quartos;

    @Test void contaPeriodoConsultasConcluidasEModalidadesComZero() {
        var data = LocalDate.now().plusDays(5);
        var paciente = new Paciente("ana@teste.com", "senha", "Ana");
        var medico = new MedicoClinicoGeral("João", "1", "1", "j@teste.com", "senha");
        ReflectionTestUtils.setField(medico, "id", 1L);
        var consulta = new ConsultaRotina(paciente, medico, data, LocalTime.NOON, "Revisão");
        consulta.confirmar(); consulta.iniciar(); consulta.concluir("Revisado");
        var agendada = new ConsultaRotina(paciente, medico, data, LocalTime.of(15, 0), "Revisão");
        var fora = new ConsultaRotina(paciente, medico, data.minusDays(1), LocalTime.NOON, "Revisão");
        fora.confirmar(); fora.iniciar(); fora.concluir("Revisado");
        var emergencia = new AtendimentoEmergencia(paciente, "Dor", Prioridade.ALTA);
        ReflectionTestUtils.setField(emergencia, "data", data);
        when(atendimentos.findAll()).thenReturn(List.of(consulta, agendada, fora, emergencia));
        var cheio = new Quarto("101", 1, 1, TipoQuarto.APARTAMENTO); cheio.ocupar();
        var parcial = new Quarto("102", 1, 3, TipoQuarto.ENFERMARIA); parcial.ocupar();
        when(quartos.findAll()).thenReturn(List.of(cheio, parcial));
        var resultado = new IndicadorService(atendimentos, quartos).calcular(data, data);
        assertEquals(1, resultado.consultasRealizadas());
        assertEquals(List.of("Consulta de rotina", "Consulta especializada", "Atendimento de emergência", "Procedimento cirúrgico"),
                new ArrayList<>(resultado.atendimentosPorModalidade().keySet()));
        assertEquals(List.of(2L, 0L, 1L, 0L), new ArrayList<>(resultado.atendimentosPorModalidade().values()));
        assertEquals(List.of(new IndicadoresResponse.IndicadorProfissional(1L, "João", "Clínica geral", 2L)),
                resultado.atendimentosPorProfissional());
        assertEquals(new IndicadoresResponse.IndicadorQuartos(2, 1, 1, 2, 4), resultado.quartos());
    }
    @Test void ordenaProfissionaisPelaQuantidadeEAgrupaPeloId() {
        var data = LocalDate.now().plusDays(5);
        var paciente = new Paciente("ana@teste.com", "senha", "Ana");
        var primeiro = new MedicoClinicoGeral("Ana", "1", "1", "a@teste.com", "senha");
        var segundo = new MedicoClinicoGeral("Bia", "2", "1", "b@teste.com", "senha");
        var mesmaLinha = new MedicoClinicoGeral("Bia", "2", "1", "b@teste.com", "senha");
        ReflectionTestUtils.setField(primeiro, "id", 1L);
        ReflectionTestUtils.setField(segundo, "id", 2L);
        ReflectionTestUtils.setField(mesmaLinha, "id", 2L);
        when(atendimentos.findAll()).thenReturn(List.of(
                new ConsultaRotina(paciente, primeiro, data, LocalTime.NOON, "Revisão"),
                new ConsultaRotina(paciente, segundo, data, LocalTime.NOON, "Revisão"),
                new ConsultaRotina(paciente, mesmaLinha, data, LocalTime.of(14, 0), "Revisão")));
        var resultado = new IndicadorService(atendimentos, quartos).calcular(data, data);
        assertEquals(List.of(2L, 1L), resultado.atendimentosPorProfissional().stream()
                .map(IndicadoresResponse.IndicadorProfissional::profissionalId).toList());
        assertEquals(2, resultado.atendimentosPorProfissional().get(0).quantidade());
    }
    @Test void periodoPadraoEVazioRetornaZeros() {
        var resultado = new IndicadorService(atendimentos, quartos).calcular(null, null);
        assertEquals(LocalDate.now().withDayOfMonth(1), resultado.dataInicio());
        assertEquals(LocalDate.now(), resultado.dataFim());
        assertEquals(0, resultado.consultasRealizadas());
        assertEquals(List.of(0L, 0L, 0L, 0L), new ArrayList<>(resultado.atendimentosPorModalidade().values()));
        assertEquals(new IndicadoresResponse.IndicadorQuartos(0, 0, 0, 0, 0), resultado.quartos());
    }
    @Test void recusaPeriodoInvertido() {
        var servico = new IndicadorService(atendimentos, quartos);
        assertThrowsExactly(RegraNegocioException.class,
                () -> servico.calcular(LocalDate.now().plusDays(1), LocalDate.now()));
        verifyNoInteractions(atendimentos, quartos);
    }
}
