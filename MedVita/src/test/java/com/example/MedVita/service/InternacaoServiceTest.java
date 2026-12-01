/*
 * =========================================================
 * TESTES: internação com vaga, lotação, paciente simultâneo e alta com liberação de leito.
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
class InternacaoServiceTest {
    @Mock InternacaoRepository internacoes;
    @Mock QuartoRepository quartos;
    @Mock PacienteRepository pacientes;
    @Mock ProfissionalSaudeRepository profissionais;
    InternacaoService servico;
    Paciente paciente = new Paciente("ana@teste.com", "senha", "Ana");
    ProfissionalSaude medico = new MedicoClinicoGeral("João", "1", "1", "j@teste.com", "senha");
    Quarto quarto = new Quarto("101", 1, 1, TipoQuarto.APARTAMENTO);
    LocalDate data = LocalDate.now();

    @BeforeEach void preparar() {
        servico = new InternacaoService(internacoes, quartos, pacientes, profissionais);
        ReflectionTestUtils.setField(paciente, "id", 1L);
        ReflectionTestUtils.setField(quarto, "id", 3L);
    }
    void prepararEntrada() {
        when(pacientes.findById(1L)).thenReturn(Optional.of(paciente));
        when(profissionais.findById(2L)).thenReturn(Optional.of(medico));
        when(quartos.buscarParaAtualizar(3L)).thenReturn(Optional.of(quarto));
    }
    InternacaoRequest requisicao() { return new InternacaoRequest(1L, 2L, 3L, data, data.plusDays(2), "Observação"); }
    @Test void internaComVagaEOcupaLeito() {
        prepararEntrada();
        when(internacoes.save(any())).thenAnswer(invocacao -> invocacao.getArgument(0));
        var resultado = servico.internar(requisicao());
        assertEquals(StatusInternacao.ATIVA, resultado.getStatus());
        assertEquals(1, quarto.getOcupacaoAtual());
        assertFalse(quarto.temVaga());
        assertSame(quarto, resultado.getQuarto());
    }
    @Test void quartoCheioImpedeInternacao() {
        prepararEntrada(); quarto.ocupar();
        assertThrowsExactly(QuartoSemVagasException.class, () -> servico.internar(requisicao()));
        assertEquals(1, quarto.getOcupacaoAtual());
        verify(internacoes, never()).save(any());
    }
    @Test void impedeInternacoesSimultaneasDoPaciente() {
        prepararEntrada();
        when(internacoes.existsByPacienteIdAndStatus(1L, StatusInternacao.ATIVA)).thenReturn(true);
        assertThrowsExactly(RegraNegocioException.class, () -> servico.internar(requisicao()));
        assertEquals(0, quarto.getOcupacaoAtual());
        verify(internacoes, never()).save(any());
    }
    @Test void altaRegistraDataELiberaLeito() {
        quarto.ocupar();
        var internacao = new Internacao(paciente, medico, quarto, data, null, "Entrada");
        when(internacoes.findById(1L)).thenReturn(Optional.of(internacao));
        when(quartos.buscarParaAtualizar(3L)).thenReturn(Optional.of(quarto));
        when(internacoes.save(any())).thenAnswer(invocacao -> invocacao.getArgument(0));
        var resultado = servico.darAlta(1L, data.plusDays(1), "Melhora");
        assertEquals(StatusInternacao.ALTA, resultado.getStatus());
        assertEquals(data.plusDays(1), resultado.getDataEfetivaAlta());
        assertEquals("Entrada\nAlta: Melhora", resultado.getObservacoes());
        assertEquals(0, quarto.getOcupacaoAtual());
        assertTrue(quarto.temVaga());
        assertThrowsExactly(RegraNegocioException.class, () -> servico.darAlta(1L, data.plusDays(1), null));
        assertEquals(0, quarto.getOcupacaoAtual());
    }
    @Test void altaAnteriorAEntradaNaoLiberaLeito() {
        quarto.ocupar();
        var internacao = new Internacao(paciente, medico, quarto, data, null, null);
        when(internacoes.findById(1L)).thenReturn(Optional.of(internacao));
        assertThrowsExactly(RegraNegocioException.class, () -> servico.darAlta(1L, data.minusDays(1), null));
        assertEquals(StatusInternacao.ATIVA, internacao.getStatus());
        assertEquals(1, quarto.getOcupacaoAtual());
    }
}
