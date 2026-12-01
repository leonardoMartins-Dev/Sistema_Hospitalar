/*
 * =========================================================
 * STATUS: IMPLEMENTADO.
 * SPRINT 3: Indicadores usam predicados e funções genéricas de contagem, agrupamento e soma.
 * RESPONSÁVEL: Grupo (Sprint 3)
 * =========================================================
 */
package com.example.MedVita.service;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToLongFunction;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.MedVita.criterio.CriteriosAtendimento;
import com.example.MedVita.criterio.CriteriosQuarto;
import com.example.MedVita.dto.IndicadoresResponse;
import com.example.MedVita.dto.IndicadoresResponse.IndicadorProfissional;
import com.example.MedVita.dto.IndicadoresResponse.IndicadorQuartos;
import com.example.MedVita.exception.RegraNegocioException;
import com.example.MedVita.models.Atendimento;
import com.example.MedVita.models.ProfissionalSaude;
import com.example.MedVita.models.Quarto;
import com.example.MedVita.models.enums.TipoAtendimento;
import com.example.MedVita.repository.AtendimentoRepository;
import com.example.MedVita.repository.QuartoRepository;

@Service
public class IndicadorService {
    private final AtendimentoRepository atendimentoRepository;
    private final QuartoRepository quartoRepository;

    public IndicadorService(AtendimentoRepository atendimentoRepository, QuartoRepository quartoRepository) {
        this.atendimentoRepository = atendimentoRepository;
        this.quartoRepository = quartoRepository;
    }

    @Transactional(readOnly = true)
    public IndicadoresResponse calcular(LocalDate dataInicio, LocalDate dataFim) {
        LocalDate hoje = LocalDate.now();
        LocalDate inicio = dataInicio == null ? hoje.withDayOfMonth(1) : dataInicio;
        LocalDate fim = dataFim == null ? hoje : dataFim;
        if (inicio.isAfter(fim)) {
            throw new RegraNegocioException("A data inicial não pode ser posterior à data final");
        }
        List<Atendimento> atendimentos = atendimentoRepository.findAll();
        Predicate<Atendimento> periodo = CriteriosAtendimento.noPeriodo(inicio, fim);
        long consultas = contar(atendimentos, CriteriosAtendimento.apenasConsultas()
                .and(CriteriosAtendimento.concluidos()).and(periodo));

        Map<TipoAtendimento, Long> quantidades = agrupar(atendimentos, periodo, Atendimento::getTipo);
        Map<String, Long> modalidades = new LinkedHashMap<>();
        for (TipoAtendimento tipo : TipoAtendimento.values()) {
            modalidades.put(tipo.getDescricao(), quantidades.getOrDefault(tipo, 0L));
        }

        Predicate<Atendimento> comProfissional = periodo.and(atendimento -> atendimento.getProfissional() != null);
        Map<Long, Long> porProfissional = agrupar(atendimentos, comProfissional,
                atendimento -> atendimento.getProfissional().getId());
        Map<Long, ProfissionalSaude> profissionais = atendimentos.stream().filter(comProfissional)
                .map(Atendimento::getProfissional)
                .collect(Collectors.toMap(ProfissionalSaude::getId, Function.identity(), (primeiro, outro) -> primeiro));
        List<IndicadorProfissional> equipe = porProfissional.entrySet().stream().map(item -> {
            ProfissionalSaude profissional = profissionais.get(item.getKey());
            return new IndicadorProfissional(item.getKey(), profissional.getNome(),
                    profissional.getAreaAtuacao(), item.getValue());
        }).sorted(Comparator.comparingLong(IndicadorProfissional::quantidade).reversed()
                .thenComparing(IndicadorProfissional::nome)).toList();

        List<Quarto> quartos = quartoRepository.findAll();
        IndicadorQuartos ocupacao = new IndicadorQuartos(contar(quartos, CriteriosQuarto.todos()),
                contar(quartos, CriteriosQuarto.disponiveis()), contar(quartos, CriteriosQuarto.ocupados()),
                somar(quartos, Quarto::getOcupacaoAtual), somar(quartos, Quarto::getCapacidadeMaxima));
        return new IndicadoresResponse(inicio, fim, consultas, modalidades, equipe, ocupacao);
    }

    private <T> long contar(Collection<T> itens, Predicate<T> criterio) {
        return itens.stream().filter(criterio).count();
    }

    private <T, K> Map<K, Long> agrupar(Collection<T> itens, Predicate<T> criterio, Function<T, K> chave) {
        return itens.stream().filter(criterio).collect(Collectors.groupingBy(chave, Collectors.counting()));
    }

    private <T> long somar(Collection<T> itens, ToLongFunction<T> valor) {
        return itens.stream().mapToLong(valor).sum();
    }
}
