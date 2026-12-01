/*
 * =========================================================
 * STATUS: IMPLEMENTADO.
 * SPRINT 3: Consulta de indicadores restrita à administração; período validado pelo serviço.
 * RESPONSÁVEL: Grupo (Sprint 3)
 * =========================================================
 */
package com.example.MedVita.controller;

import java.time.LocalDate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.example.MedVita.dto.IndicadoresResponse;
import com.example.MedVita.service.IndicadorService;

@RestController
public class IndicadorController {
    private final IndicadorService indicadorService;

    public IndicadorController(IndicadorService indicadorService) { this.indicadorService = indicadorService; }

    @GetMapping("/indicadores")
    @PreAuthorize("hasRole('ADMIN')")
    public IndicadoresResponse indicadores(@RequestParam(required = false) LocalDate dataInicio,
            @RequestParam(required = false) LocalDate dataFim) {
        return indicadorService.calcular(dataInicio, dataFim);
    }
}
