/*
 * =========================================================
 * TESTES: criação, bloqueios, reagendamento, pesquisa e disponibilidade de consultas.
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
class ConsultaServiceTest {
    @Mock AtendimentoRepository atendimentos;
    @Mock ConsultaRepository consultas;
    @Mock ConsultaRotinaRepository rotinas;
    @Mock PacienteRepository pacientes;
    @Mock ProfissionalSaudeRepository profissionais;
    @Mock ProcedimentoCirurgicoRepository procedimentos;
    ConsultaService servico;
    Paciente paciente = new Paciente("ana@teste.com", "senha", "Ana");
    MedicoClinicoGeral medico = new MedicoClinicoGeral("João", "1", "1", "j@teste.com", "senha");
    LocalDate data = LocalDate.now().plusDays(5);

    @BeforeEach void preparar() {
        servico = new ConsultaService(atendimentos, consultas, rotinas, pacientes, profissionais,
                new AgendaService(atendimentos, procedimentos));
        ReflectionTestUtils.setField(paciente, "id", 1L);
        ReflectionTestUtils.setField(medico, "id", 2L);
    }
    ConsultaRotina consulta(int minuto) {
        return new ConsultaRotina(paciente, medico, data, LocalTime.of(14, minuto), "Revisão");
    }
    ConsultaRequest requisicao(int minuto) {
        return new ConsultaRequest(TipoAtendimento.ROTINA, 1L, 2L, data, LocalTime.of(14, minuto), "Revisão", null);
    }
    void prepararCadastro() {
        when(pacientes.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionais.findById(2L)).thenReturn(Optional.of(medico));
    }
    @Test void criaConsultaLivreComoAgendada() {
        prepararCadastro();
        when(atendimentos.save(any())).thenAnswer(invocacao -> invocacao.getArgument(0));
        var resultado = servico.criar(requisicao(0));
        assertEquals(StatusConsulta.AGENDADA, resultado.getStatus());
        assertEquals(paciente, resultado.getPaciente());
        assertEquals(data.atTime(14, 30), resultado.getFim());
    }
    @Test void criacaoRecusaSobreposicao() {
        prepararCadastro();
        when(atendimentos.findByProfissionalIdAndDataBetween(2L, data.minusDays(1), data.plusDays(1)))
                .thenReturn(List.of(consulta(0)));
        assertThrowsExactly(AtendimentoIndisponivelException.class, () -> servico.criar(requisicao(15)));
        verify(atendimentos, never()).save(any());
    }
    @Test void reagendamentoMantemAntigaCanceladaESalvaNova() {
        var antiga = consulta(0); antiga.cancelar();
        when(consultas.findById(1L)).thenReturn(Optional.of(antiga));
        when(atendimentos.save(any())).thenAnswer(invocacao -> invocacao.getArgument(0));
        var nova = servico.reagendar(1L, data.plusDays(1), LocalTime.of(15, 0));
        assertNotSame(antiga, nova);
        assertEquals(StatusConsulta.AGENDADA, nova.getStatus());
        assertEquals(data.plusDays(1), nova.getData());
        assertEquals(StatusConsulta.CANCELADA, antiga.getStatus());
        assertEquals(data, antiga.getData());
    }
    @Test void reagendamentoTambemVerificaPacienteSimultaneo() {
        var antiga = consulta(0); antiga.cancelar();
        when(consultas.findById(1L)).thenReturn(Optional.of(antiga));
        when(atendimentos.findByPacienteIdAndDataBetween(1L, data.minusDays(1), data.plusDays(1)))
                .thenReturn(List.of(consulta(15)));
        assertThrowsExactly(AtendimentoIndisponivelException.class,
                () -> servico.reagendar(1L, data, LocalTime.of(14, 0)));
        verify(atendimentos, never()).save(any());
    }
    @Test void consultaConcluidaNaoPodeSerCancelada() {
        var consulta = consulta(0); consulta.confirmar(); consulta.iniciar(); consulta.concluir("Revisado");
        when(atendimentos.findById(1L)).thenReturn(Optional.of(consulta));
        assertThrowsExactly(RegraNegocioException.class, () -> servico.cancelar(1L));
        assertEquals(StatusConsulta.CONCLUIDA, consulta.getStatus());
    }
    @Test void pesquisaFiltraEOrdenaPeloComportamentoRecebido() {
        var cedo = consulta(0); var tarde = consulta(30);
        when(atendimentos.findAll()).thenReturn(List.of(cedo, tarde));
        assertEquals(List.of(tarde, cedo), servico.pesquisar(CriteriosAtendimento.todos(), OrdemAtendimento.DATA_DESC.comparador()));
        assertEquals(List.of(), servico.listar(TipoAtendimento.CIRURGIA));
        assertEquals(List.of(tarde, cedo), servico.listarDoPaciente(1L));
        assertEquals(List.of(), servico.listarDoPaciente(9L));
    }
    @Test void profissionaisDisponiveisConsideramTrintaMinutos() {
        when(profissionais.findAll()).thenReturn(List.of(medico));
        when(atendimentos.findByProfissionalIdAndDataBetween(2L, data.minusDays(1), data.plusDays(1)))
                .thenReturn(List.of(consulta(0)));
        assertEquals(List.of(), servico.profissionaisDisponiveis(null, data, LocalTime.of(14, 15)));
        assertEquals(List.of(medico), servico.profissionaisDisponiveis(null, data, LocalTime.of(14, 30)));
    }
}
