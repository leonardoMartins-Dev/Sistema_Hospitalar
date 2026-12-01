/*
 * =========================================================
 * TESTES: composição dos filtros HTTP e contrato do catálogo de salas.
 * STATUS: IMPLEMENTADO.
 * SPRINT 3: testes unitários sem contexto Spring e sem banco de dados.
 * RESPONSÁVEL: Grupo (Sprint 3)
 * =========================================================
 */
package com.example.MedVita.controller;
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

import com.example.MedVita.service.*;

@ExtendWith(MockitoExtension.class)
class PesquisaControllerTest {
    @Mock AtendimentoRepository atendimentos;
    @Mock ConsultaRepository consultas;
    @Mock ConsultaRotinaRepository rotinas;
    @Mock PacienteRepository pacientes;
    @Mock ProfissionalSaudeRepository profissionais;
    @Mock ProcedimentoCirurgicoRepository procedimentos;
    @Mock PacienteService pacienteService;

    @Test void parametrosCompostosSelecionamSomenteAtendimentoCorrespondente() {
        var paciente = new Paciente("ana@teste.com", "senha", "Ana");
        var medico = new MedicoClinicoGeral("João", "1", "1", "j@teste.com", "senha");
        ReflectionTestUtils.setField(paciente, "id", 1L);
        ReflectionTestUtils.setField(medico, "id", 2L);
        var data = LocalDate.now().plusDays(5);
        var consulta = new ConsultaRotina(paciente, medico, data, LocalTime.NOON, "Revisão");
        var cancelada = new ConsultaRotina(paciente, medico, data, LocalTime.of(14, 0), "Revisão"); cancelada.cancelar();
        when(atendimentos.findAll()).thenReturn(List.of(consulta, cancelada));
        var servico = new ConsultaService(atendimentos, consultas, rotinas, pacientes, profissionais,
                new AgendaService(atendimentos, procedimentos));
        var controlador = new ConsultaController(servico, pacienteService, profissionais);
        assertEquals(List.of(consulta), controlador.listar(TipoAtendimento.ROTINA, 1L, 2L, "AGENDADA", data, data, OrdemAtendimento.DATA));
        assertEquals(List.of(cancelada, consulta), controlador.listar(TipoAtendimento.ROTINA, null, null, null, null, null, OrdemAtendimento.DATA_DESC));
        assertEquals(List.of(), controlador.listar(null, 9L, null, null, null, null, OrdemAtendimento.DATA_DESC));
    }
    @Test void catalogoDeSalasExpõeValoresEDescricoes() {
        var salas = new EmergenciaCirurgiaController(null).salas();
        assertEquals(List.of(
                Map.of("valor", "SALA_1", "descricao", "Sala 1"),
                Map.of("valor", "SALA_2", "descricao", "Sala 2"),
                Map.of("valor", "SALA_3", "descricao", "Sala 3"),
                Map.of("valor", "SALA_4", "descricao", "Sala 4")), salas);
    }
}
