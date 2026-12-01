/*
 * =========================================================
 * TESTES: conflitos de profissional, paciente e sala; intervalos e virada de dia.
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
class AgendaServiceTest {
    @Mock AtendimentoRepository atendimentos;
    @Mock ProcedimentoCirurgicoRepository procedimentos;
    AgendaService agenda;
    LocalDate data = LocalDate.now().plusDays(5);
    Paciente paciente = new Paciente("ana@teste.com", "senha", "Ana");
    ProfissionalSaude medico = new MedicoClinicoGeral("João", "1", "1", "joao@teste.com", "senha");

    @BeforeEach void preparar() {
        agenda = new AgendaService(atendimentos, procedimentos);
        ReflectionTestUtils.setField(paciente, "id", 1L);
        ReflectionTestUtils.setField(medico, "id", 2L);
    }
    ConsultaRotina consulta(int minuto) {
        return new ConsultaRotina(paciente, medico, data, LocalTime.of(14, minuto), "Revisão");
    }
    void reservarProfissional(Atendimento atendimento) {
        when(atendimentos.findByProfissionalIdAndDataBetween(2L, data.minusDays(1), data.plusDays(1)))
                .thenReturn(List.of(atendimento));
    }
    @Test void recusaSobreposicaoDoProfissional() {
        reservarProfissional(consulta(0));
        var erro = assertThrowsExactly(AtendimentoIndisponivelException.class,
                () -> agenda.verificarDisponibilidade(consulta(15)));
        assertEquals("O profissional já tem atendimento neste horário", erro.getMessage());
    }
    @Test void permiteConsultaAdjacente() {
        reservarProfissional(consulta(0));
        assertDoesNotThrow(() -> agenda.verificarDisponibilidade(consulta(30)));
    }
    @Test void consultaCanceladaNaoBloqueia() {
        var cancelada = consulta(0);
        cancelada.cancelar();
        reservarProfissional(cancelada);
        assertDoesNotThrow(() -> agenda.verificarDisponibilidade(consulta(15)));
    }
    @Test void recusaPacienteSimultaneoMesmoComOutroProfissional() {
        var anterior = consulta(0);
        ReflectionTestUtils.setField(anterior, "profissional", new MedicoClinicoGeral("Outro", "3", "1", "outro@teste.com", "senha"));
        when(atendimentos.findByPacienteIdAndDataBetween(1L, data.minusDays(1), data.plusDays(1)))
                .thenReturn(List.of(anterior));
        var erro = assertThrowsExactly(AtendimentoIndisponivelException.class,
                () -> agenda.verificarDisponibilidade(consulta(15)));
        assertEquals("O paciente já tem um atendimento neste horário", erro.getMessage());
    }
    ProcedimentoCirurgico cirurgia(SalaCirurgica sala) {
        return new ProcedimentoCirurgico(paciente, medico, data, LocalTime.of(13, 0),
                "Procedimento", TipoCirurgia.ELETIVA, null, sala, 120);
    }
    @Test void salaReservadaBloqueiaMasOutraSalaPermite() {
        when(procedimentos.findBySalaAndDataBetween(SalaCirurgica.SALA_1, data.minusDays(1), data.plusDays(1)))
                .thenReturn(List.of(cirurgia(SalaCirurgica.SALA_1)));
        var erro = assertThrowsExactly(AtendimentoIndisponivelException.class,
                () -> agenda.verificarSalaLivre(cirurgia(SalaCirurgica.SALA_1)));
        assertEquals("A Sala 1 já está reservada neste período", erro.getMessage());
        assertDoesNotThrow(() -> agenda.verificarSalaLivre(cirurgia(SalaCirurgica.SALA_2)));
    }
    @Test void disponibilidadeConsideraDuracaoDaCirurgia() {
        reservarProfissional(cirurgia(SalaCirurgica.SALA_1));
        assertFalse(agenda.profissionalLivre(2L, data, LocalTime.of(14, 30), 30));
        assertTrue(agenda.profissionalLivre(2L, data, LocalTime.of(15, 0), 30));
        assertThrowsExactly(AtendimentoIndisponivelException.class,
                () -> agenda.verificarDisponibilidade(consulta(15)));
    }
    @Test void consultaDoDiaSeguinteEncontraCirurgiaDaVespera() {
        var cirurgia = cirurgia(SalaCirurgica.SALA_1);
        ReflectionTestUtils.setField(cirurgia, "data", data.minusDays(1));
        ReflectionTestUtils.setField(cirurgia, "horario", LocalTime.of(23, 30));
        reservarProfissional(cirurgia);
        var consulta = consulta(0);
        ReflectionTestUtils.setField(consulta, "horario", LocalTime.of(0, 30));
        assertThrowsExactly(AtendimentoIndisponivelException.class,
                () -> agenda.verificarDisponibilidade(consulta));
        assertFalse(agenda.profissionalLivre(2L, data, LocalTime.of(0, 30), 30));
    }
}
