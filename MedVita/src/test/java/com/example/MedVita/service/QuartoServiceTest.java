/*
 * =========================================================
 * TESTES: cadastro de quartos e filtros funcionais por tipo e vagas.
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
class QuartoServiceTest {
    @Mock QuartoRepository quartos;
    @Test void cadastroNormalizaNumeroEComecaVazio() {
        var dados = new Quarto(" 101 ", 1, 1, TipoQuarto.APARTAMENTO); dados.ocupar();
        when(quartos.save(any())).thenAnswer(invocacao -> invocacao.getArgument(0));
        var resultado = new QuartoService(quartos).cadastrar(dados);
        assertEquals("101", resultado.getNumero());
        assertEquals(0, resultado.getOcupacaoAtual());
        assertTrue(resultado.temVaga());
    }
    @Test void numeroRepetidoImpedeCadastro() {
        when(quartos.existsByNumero("101")).thenReturn(true);
        assertThrowsExactly(RegraNegocioException.class, () -> new QuartoService(quartos)
                .cadastrar(new Quarto("101", 1, 1, TipoQuarto.APARTAMENTO)));
        verify(quartos, never()).save(any());
    }
    @Test void capacidadeIncompativelImpedeCadastro() {
        assertThrowsExactly(RegraNegocioException.class, () -> new QuartoService(quartos)
                .cadastrar(new Quarto("101", 1, 3, TipoQuarto.APARTAMENTO)));
        verify(quartos, never()).save(any());
    }
    @Test void filtraPorTipoEDisponibilidadeNosDoisSentidos() {
        var cheio = new Quarto("101", 1, 1, TipoQuarto.APARTAMENTO); cheio.ocupar();
        var livre = new Quarto("102", 1, 1, TipoQuarto.UTI);
        when(quartos.findAllByOrderByAndarAscNumeroAsc()).thenReturn(List.of(cheio, livre));
        var servico = new QuartoService(quartos);
        assertEquals(List.of(livre), servico.listar(CriteriosQuarto.disponiveis()));
        assertEquals(List.of(cheio), servico.listar(null, false));
        assertEquals(List.of(), servico.listar(TipoQuarto.APARTAMENTO, true));
        assertEquals(List.of(cheio, livre), servico.listar(null, null));
        assertEquals(List.of(livre), servico.listarDisponiveis());
    }
}
