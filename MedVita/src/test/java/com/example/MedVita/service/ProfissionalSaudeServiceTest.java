/*
 * =========================================================
 * TESTES: cadastro, bloqueio de remoção e matriz polimórfica de compatibilidade.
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

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class ProfissionalSaudeServiceTest {
    @Mock ProfissionalSaudeRepository profissionais;
    @Mock PacienteService pacientes;
    @Mock PasswordEncoder codificador;
    ProfissionalSaudeService servico;
    @BeforeEach void preparar() { servico = new ProfissionalSaudeService(profissionais, pacientes, codificador); }
    ProfissionalRequest requisicao() {
        return new ProfissionalRequest(CategoriaProfissional.ESPECIALISTA, "Ana", " 123 ", "1",
                " ANA@TESTE.COM ", "senha", Especialidade.CARDIOLOGIA, null);
    }
    @Test void cadastraEspecialistaComDadosNormalizados() {
        when(codificador.encode("senha")).thenReturn("senha-codificada");
        when(profissionais.save(any())).thenAnswer(invocacao -> invocacao.getArgument(0));
        var resultado = servico.cadastrar(requisicao());
        assertEquals("ana@teste.com", resultado.getEmail());
        assertEquals("123", resultado.getRegistroProfissional());
        assertEquals("senha-codificada", resultado.getPasswordHash());
        assertTrue(resultado.podeRealizar(TipoAtendimento.ESPECIALIZADA, Especialidade.CARDIOLOGIA));
        assertFalse(resultado.podeRealizar(TipoAtendimento.ESPECIALIZADA, Especialidade.ORTOPEDIA));
    }
    @Test void emailRepetidoImpedeCadastro() {
        when(profissionais.existsByEmail("ana@teste.com")).thenReturn(true);
        assertThrowsExactly(RegraNegocioException.class, () -> servico.cadastrar(requisicao()));
        verify(profissionais, never()).save(any());
    }
    @Test void profissionalComHistoricoNaoPodeSerRemovido() {
        var medico = new MedicoClinicoGeral("João", "1", "1", "j@teste.com", "senha");
        when(profissionais.findById(1L)).thenReturn(Optional.of(medico));
        doThrow(new DataIntegrityViolationException("Vínculo existente")).when(profissionais).flush();
        assertThrowsExactly(RegraNegocioException.class, () -> servico.remover(1L));
    }
    @Test void matrizDeCompatibilidadeRespeitaCadaCategoria() {
        var clinico = new MedicoClinicoGeral("João", "1", "1", "j@teste.com", "senha");
        var especialista = new MedicoEspecialista("Ana", "2", "1", "a@teste.com", "senha", Especialidade.CARDIOLOGIA);
        var cirurgiao = new Cirurgiao("Bia", "3", "1", "b@teste.com", "senha", "Geral");
        var tipos = List.of(TipoAtendimento.ROTINA, TipoAtendimento.ESPECIALIZADA, TipoAtendimento.EMERGENCIA, TipoAtendimento.CIRURGIA);
        var medicos = List.of(clinico, especialista, cirurgiao);
        boolean[][] esperado = {{true, false, true, false}, {false, true, true, false}, {false, false, false, true}};
        for (int medico = 0; medico < medicos.size(); medico++) {
            for (int tipo = 0; tipo < tipos.size(); tipo++) {
                var profissional = medicos.get(medico); var modalidade = tipos.get(tipo);
                assertEquals(esperado[medico][tipo], profissional.podeRealizar(modalidade, Especialidade.CARDIOLOGIA));
                if (esperado[medico][tipo]) {
                    assertDoesNotThrow(() -> profissional.verificarSePodeRealizar(modalidade, Especialidade.CARDIOLOGIA));
                } else {
                    assertThrowsExactly(ProfissionalIncompativelException.class,
                            () -> profissional.verificarSePodeRealizar(modalidade, Especialidade.CARDIOLOGIA));
                }
            }
        }
    }
}
