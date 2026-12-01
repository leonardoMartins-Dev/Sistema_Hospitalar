package com.example.MedVita.service;

import com.example.MedVita.criterio.OrdemEmergencia;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.MedVita.dto.CirurgiaRequest;
import com.example.MedVita.dto.EmergenciaRequest;
import com.example.MedVita.exception.RecursoNaoEncontradoException;
import com.example.MedVita.exception.RegraNegocioException;
import com.example.MedVita.models.AtendimentoEmergencia;
import com.example.MedVita.models.Paciente;
import com.example.MedVita.models.ProcedimentoCirurgico;
import com.example.MedVita.models.ProfissionalSaude;
import com.example.MedVita.models.enums.CategoriaProfissional;
import com.example.MedVita.models.enums.StatusEmergencia;
import com.example.MedVita.repository.AtendimentoEmergenciaRepository;
import com.example.MedVita.repository.PacienteRepository;
import com.example.MedVita.repository.ProcedimentoCirurgicoRepository;
import com.example.MedVita.repository.ProfissionalSaudeRepository;

/*
 * SPRINT 3: Ordenação funcional da fila; agendamento reserva duração, profissional, paciente e sala.
 * RESPONSÁVEL: Grupo (Sprint 3)
 *
 * =========================================================
 * SERVIÇO DE EMERGÊNCIAS E PROCEDIMENTOS CIRÚRGICOS
 * =========================================================
 *
 * STATUS: IMPLEMENTADO.
 * RESPONSÁVEL: Leonardo Gonzaga (Sprint 2)
 *
 * O QUE É
 * O que é ESPECÍFICO de emergência e cirurgia: criar, assumir a emergência,
 * fila por prioridade e lista de procedimentos do cirurgião.
 * Iniciar, concluir e cancelar NÃO ficam aqui: as rotas genéricas do
 * ConsultaController (João Pedro) já fazem isso para qualquer atendimento,
 * chamando os métodos que AtendimentoEmergencia e ProcedimentoCirurgico
 * sobrescrevem. Assim este arquivo e o ConsultaService não se misturam.
 *
 * USA (repositórios e AgendaService)
 *   AtendimentoEmergenciaRepository, ProcedimentoCirurgicoRepository  (desta parte)
 *   PacienteRepository           (já existe) -> findById
 *   ProfissionalSaudeRepository  (Leonardo Martins) -> findById
 *
 * MÉTODOS
 *   registrarEmergencia(req)             cria a emergência, ainda sem médico
 *   assumirEmergencia(id, profissional)  o médico assume e o atendimento começa
 *   filaEmergencia(status, ordem)        prioridade com desempate por chegada, ou chegada
 *   agendarCirurgia(req)                 valida e confere profissional, paciente e sala
 *   listarProcedimentosDoCirurgiao(id)   só para quem é cirurgião
 */
@Service
public class EmergenciaCirurgiaService {

    private final AgendaService agendaService;
    private final AtendimentoEmergenciaRepository emergenciaRepository;
    private final ProcedimentoCirurgicoRepository procedimentoRepository;
    private final PacienteRepository pacienteRepository;
    private final ProfissionalSaudeRepository profissionalSaudeRepository;

    public EmergenciaCirurgiaService(
            AtendimentoEmergenciaRepository emergenciaRepository,
            ProcedimentoCirurgicoRepository procedimentoRepository,
            PacienteRepository pacienteRepository,
            ProfissionalSaudeRepository profissionalSaudeRepository, AgendaService agendaService) {
        this.agendaService = agendaService;
        this.emergenciaRepository = emergenciaRepository;
        this.procedimentoRepository = procedimentoRepository;
        this.pacienteRepository = pacienteRepository;
        this.profissionalSaudeRepository = profissionalSaudeRepository;
    }

    // =========================================================
    // EMERGÊNCIA
    // =========================================================

    //REGISTRA A CHEGADA DO PACIENTE (SEM MÉDICO AINDA)
    @Transactional
    public AtendimentoEmergencia registrarEmergencia(EmergenciaRequest req) {
        Paciente paciente = buscarPaciente(req.pacienteId());

        AtendimentoEmergencia emergencia =
                new AtendimentoEmergencia(paciente, req.motivo(), req.prioridade());
        emergencia.validar();

        return emergenciaRepository.save(emergencia);
    }

    //UM MÉDICO ASSUME A EMERGÊNCIA E JÁ COMEÇA O ATENDIMENTO
    @Transactional
    public AtendimentoEmergencia assumirEmergencia(Long id, Long profissionalId) {
        AtendimentoEmergencia emergencia = emergenciaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Emergência " + id + " não encontrada"));

        ProfissionalSaude medico = buscarProfissional(profissionalId);

        emergencia.atribuirProfissional(medico); // o cirurgião é recusado aqui
        emergencia.iniciar();

        return emergenciaRepository.save(emergencia);
    }

    //FILA ORDENADA POR PRIORIDADE (SEM STATUS = QUEM AINDA AGUARDA)
    public List<AtendimentoEmergencia> filaEmergencia(StatusEmergencia status) {
        return filaEmergencia(status, OrdemEmergencia.PRIORIDADE);
    }

    public List<AtendimentoEmergencia> filaEmergencia(StatusEmergencia status, OrdemEmergencia ordem) {
        if (status == null) {
            status = StatusEmergencia.AGUARDANDO_AVALIACAO;
        }

        return emergenciaRepository.findByStatus(status).stream()
                .sorted((ordem == null ? OrdemEmergencia.PRIORIDADE : ordem).comparador())
                .toList();
    }

    // =========================================================
    // CIRURGIA
    // =========================================================

    //AGENDA UM PROCEDIMENTO CIRÚRGICO
    @Transactional
    public ProcedimentoCirurgico agendarCirurgia(CirurgiaRequest req) {
        Paciente paciente = buscarPaciente(req.pacienteId());
        ProfissionalSaude cirurgiao = buscarProfissional(req.cirurgiaoId());

        if (req.duracaoMinutos() == null) {
            throw new RegraNegocioException("Informe a duração da cirurgia");
        }
        ProcedimentoCirurgico procedimento = new ProcedimentoCirurgico(
                paciente, cirurgiao, req.data(), req.horario(),
                req.descricaoProcedimento(), req.tipoCirurgia(),
                req.observacoesPreOperatorias(), req.sala(), req.duracaoMinutos());

        // só aceita Cirurgiao, data futura e campos obrigatórios
        procedimento.validar();

        agendaService.verificarDisponibilidade(procedimento);
        agendaService.verificarSalaLivre(procedimento);

        return procedimentoRepository.save(procedimento);
    }

    //PROCEDIMENTOS DE UM CIRURGIÃO (MAIS RECENTES PRIMEIRO)
    public List<ProcedimentoCirurgico> listarProcedimentosDoCirurgiao(Long cirurgiaoId) {
        ProfissionalSaude profissional = buscarProfissional(cirurgiaoId);

        if (profissional.getCategoria() != CategoriaProfissional.CIRURGIAO) {
            throw new RegraNegocioException(profissional.getNome() + " não é cirurgião");
        }

        return procedimentoRepository.findByProfissionalIdOrderByDataDescHorarioDesc(cirurgiaoId);
    }

    // =========================================================
    // AUXILIARES
    // =========================================================

    private Paciente buscarPaciente(Long id) {
        if (id == null) {
            throw new RegraNegocioException("Informe o paciente");
        }
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Paciente " + id + " não encontrado"));
    }

    private ProfissionalSaude buscarProfissional(Long id) {
        if (id == null) {
            throw new RegraNegocioException("Informe o profissional");
        }
        return profissionalSaudeRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Profissional " + id + " não encontrado"));
    }
}
