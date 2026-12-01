package com.example.MedVita.models;

import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import com.example.MedVita.exception.*;
import com.example.MedVita.models.enums.*;
import static org.junit.jupiter.api.Assertions.*;

/*
 * TESTES DOS ATENDIMENTOS
 * STATUS: IMPLEMENTADO.
 * SPRINT 3: intervalos, compatibilidade, duração e lotação dos quartos.
 * RESPONSÁVEL: Grupo (Sprint 3)
 */
class AtendimentoTest {
    private final Paciente paciente = new Paciente("ana@teste.com", "senha", "Ana");
    private final MedicoClinicoGeral clinico = new MedicoClinicoGeral("João", "1", "1", "joao@teste.com", "senha");
    private final Cirurgiao cirurgiao = new Cirurgiao("José", "2", "1", "jose@teste.com", "senha", "Geral");
    private final LocalDate data = LocalDate.now().plusDays(5);

    private ConsultaRotina consulta(int minuto) {
        return new ConsultaRotina(paciente, clinico, data, LocalTime.of(14, minuto), "Revisão");
    }

    @Test void detectaSobreposicaoMasPermiteIntervalosAdjacentes() {
        assertTrue(consulta(0).conflitaCom(consulta(15)));
        assertFalse(consulta(0).conflitaCom(consulta(30)));
    }

    @Test void cancelamentoLiberaAgenda() {
        var cancelada = consulta(0);
        cancelada.cancelar();
        assertFalse(cancelada.conflitaCom(consulta(15)));
        assertFalse(consulta(15).conflitaCom(cancelada));
    }

    @Test void mesmaLinhaPersistidaNaoConflita() {
        var primeira = consulta(0);
        var segunda = consulta(0);
        ReflectionTestUtils.setField(primeira, "id", 1L);
        ReflectionTestUtils.setField(segunda, "id", 1L);
        assertFalse(primeira.conflitaCom(segunda));
        ReflectionTestUtils.setField(segunda, "id", 2L);
        assertTrue(primeira.conflitaCom(segunda));
    }

    @Test void cirurgiaPodeSobreporConsultaEAtravessarMeiaNoite() {
        var cirurgia = new ProcedimentoCirurgico(paciente, cirurgiao, data, LocalTime.of(23, 30),
                "Procedimento", TipoCirurgia.ELETIVA, null, SalaCirurgica.SALA_1, 120);
        var consulta = new ConsultaRotina(paciente, clinico, data.plusDays(1), LocalTime.of(0, 30), "Revisão");
        assertTrue(cirurgia.conflitaCom(consulta));
        assertTrue(consulta.conflitaCom(cirurgia));
        assertEquals(data.plusDays(1).atTime(1, 30), cirurgia.getFim());
    }

    @Test void recusaEspecialidadeIncompativel() {
        var especialista = new MedicoEspecialista("Maria", "3", "1", "maria@teste.com", "senha", Especialidade.ORTOPEDIA);
        var consulta = new ConsultaEspecializada(paciente, especialista, data, LocalTime.NOON, "Revisão", Especialidade.CARDIOLOGIA);
        assertThrowsExactly(ProfissionalIncompativelException.class, consulta::validar);
    }

    @Test void recusaClinicoNaCirurgia() {
        var cirurgia = new ProcedimentoCirurgico(paciente, clinico, data, LocalTime.NOON,
                "Procedimento", TipoCirurgia.ELETIVA, null, SalaCirurgica.SALA_1, 60);
        assertThrowsExactly(ProfissionalIncompativelException.class, cirurgia::validar);
    }

    @Test void validaSalaEDuracaoObrigatoriasELimites() {
        for (int duracao : new int[]{0, 14, 721}) {
            var cirurgia = new ProcedimentoCirurgico(paciente, cirurgiao, data, LocalTime.NOON,
                    "Procedimento", TipoCirurgia.ELETIVA, null, SalaCirurgica.SALA_1, duracao);
            assertThrowsExactly(RegraNegocioException.class, cirurgia::validar);
        }
        for (int duracao : new int[]{15, 720}) {
            var cirurgia = new ProcedimentoCirurgico(paciente, cirurgiao, data, LocalTime.NOON,
                    "Procedimento", TipoCirurgia.ELETIVA, null, SalaCirurgica.SALA_1, duracao);
            assertDoesNotThrow(cirurgia::validar);
        }
        var semSala = new ProcedimentoCirurgico(paciente, cirurgiao, data, LocalTime.NOON,
                "Procedimento", TipoCirurgia.ELETIVA, null, null, 60);
        assertThrowsExactly(RegraNegocioException.class, semSala::validar);
    }

    @Test void emergenciaNaoBloqueiaERecusaCirurgiao() {
        var emergencia = new AtendimentoEmergencia(paciente, "Dor", Prioridade.ALTA);
        ReflectionTestUtils.setField(emergencia, "data", data);
        ReflectionTestUtils.setField(emergencia, "horario", LocalTime.of(14, 15));
        assertFalse(emergencia.conflitaCom(consulta(0)));
        assertThrowsExactly(ProfissionalIncompativelException.class, () -> emergencia.atribuirProfissional(cirurgiao));
        assertNull(emergencia.getProfissional());
    }

    @Test void cirurgiaCanceladaLiberaIntervalo() {
        var cirurgia = new ProcedimentoCirurgico(paciente, cirurgiao, data, LocalTime.of(13, 0),
                "Procedimento", TipoCirurgia.ELETIVA, null, SalaCirurgica.SALA_1, 120);
        assertTrue(cirurgia.conflitaCom(consulta(0)));
        cirurgia.cancelar();
        assertFalse(cirurgia.conflitaCom(consulta(0)));
    }

    @Test void especialidadeCompativelPermiteConsulta() {
        var especialista = new MedicoEspecialista("Maria", "3", "1", "maria@teste.com", "senha", Especialidade.CARDIOLOGIA);
        var consulta = new ConsultaEspecializada(paciente, especialista, data, LocalTime.NOON, "Revisão", Especialidade.CARDIOLOGIA);
        assertDoesNotThrow(consulta::validar);
        assertEquals(data.atTime(12, 30), consulta.getFim());
    }

    @Test void jsonPreservaDuracaoESituacaoSemExporInicioEFimCalculados() throws Exception {
        var mapeador = new com.fasterxml.jackson.databind.ObjectMapper().findAndRegisterModules();
        var cirurgia = new ProcedimentoCirurgico(paciente, cirurgiao, data, LocalTime.NOON,
                "Procedimento", TipoCirurgia.ELETIVA, null, SalaCirurgica.SALA_2, 90);
        var json = mapeador.readTree(mapeador.writeValueAsString(cirurgia));
        assertEquals(90, json.get("duracaoMinutos").asInt());
        assertEquals("SALA_2", json.get("sala").asText());
        assertEquals("AGENDADO", json.get("status").asText());
        assertFalse(json.has("inicio"));
        assertFalse(json.has("fim"));
        assertEquals(30, mapeador.readTree(mapeador.writeValueAsString(consulta(0))).get("duracaoMinutos").asInt());
    }

    @Test void quartoCheioLancaExcecaoEspecificaSemAumentarOcupacao() {
        var quarto = new Quarto("101", 1, 1, TipoQuarto.APARTAMENTO);
        quarto.ocupar();
        assertThrowsExactly(QuartoSemVagasException.class, quarto::ocupar);
        assertEquals(1, quarto.getOcupacaoAtual());
    }
}
