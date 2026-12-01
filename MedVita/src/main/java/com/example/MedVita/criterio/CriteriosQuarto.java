/*
 * =========================================================
 * STATUS: IMPLEMENTADO.
 * SPRINT 3: Filtros combináveis de tipo e disponibilidade de quartos.
 * RESPONSÁVEL: Grupo (Sprint 3)
 * =========================================================
 */
package com.example.MedVita.criterio;

import java.util.function.Predicate;
import com.example.MedVita.models.Quarto;
import com.example.MedVita.models.enums.TipoQuarto;

public final class CriteriosQuarto {
    private CriteriosQuarto() {}

    public static Predicate<Quarto> todos() { return quarto -> true; }
    public static Predicate<Quarto> disponiveis() { return Quarto::temVaga; }
    public static Predicate<Quarto> ocupados() { return disponiveis().negate(); }
    public static Predicate<Quarto> doTipo(TipoQuarto tipo) {
        return tipo == null ? todos() : quarto -> quarto.getTipo() == tipo;
    }
}
