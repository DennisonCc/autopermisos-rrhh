package com.autopermisos.rrhh.trabajadores;

import java.time.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TrabajadorServiceTest {
    private final TrabajadorSourcePort source = mock(TrabajadorSourcePort.class);
    private final TrabajadorService service = new TrabajadorService(source,
            Clock.fixed(Instant.parse("2026-12-15T04:00:00Z"), ZoneId.of("America/Guayaquil")));

    @Test
    void antiguedadUsaFechaOriginalYDiaLocal() {
        when(source.obtener("1")).thenReturn(Optional.of(trabajador(LocalDate.of(2019, 12, 15), "Ventas")));
        assertThat(service.obtener("1").antiguedad()).isEqualTo("6 años y 11 meses");
        assertThat(service.obtener("1").faltantes()).isEmpty();
    }

    @Test
    void detectaIngresoAusenteFuturoYProcedenciaAusente() {
        when(source.obtener("1")).thenReturn(Optional.of(trabajador(null, null)));
        assertThat(service.obtener("1").faltantes()).containsExactly("Área de procedencia", "Fecha de ingreso original");
        when(source.obtener("1")).thenReturn(Optional.of(trabajador(LocalDate.of(2030, 1, 1), "Ventas")));
        assertThat(service.obtener("1").faltantes()).contains("Fecha de ingreso válida (no futura)");
        assertThat(service.obtener("1").antiguedad()).isEqualTo("No disponible");
    }

    @Test
    void busquedaInvalidaNoConsultaFuente() {
        assertThat(service.buscar(" ")).isEmpty();
        assertThat(service.buscar(null)).isEmpty();
        assertThat(service.buscar("a".repeat(101))).isEmpty();
        verifyNoInteractions(source);
    }

    @Test
    void detectaEmpresaYAreaVaciasSinInventarDatos() {
        when(source.obtener("1")).thenReturn(Optional.of(new Trabajador("1", "ID-1", "Ana", " ", null,
                LocalDate.of(2020, 1, 1), " ")));
        assertThat(service.obtener("1").faltantes()).containsExactly("Empresa actual", "Área actual", "Área de procedencia");
        when(source.obtener("1")).thenReturn(Optional.of(new Trabajador("1", "ID-1", "Ana", null, " ",
                LocalDate.of(2020, 1, 1), "Ventas")));
        assertThat(service.obtener("1").faltantes()).containsExactly("Empresa actual", "Área actual");
    }

    @Test
    void nacimientoLaboralHoyNoProduceAntiguedadNegativa() {
        when(source.obtener("1")).thenReturn(Optional.of(trabajador(LocalDate.of(2026, 12, 14), "Ventas")));
        assertThat(service.obtener("1").antiguedad()).isEqualTo("0 años y 0 meses");
    }

    @Test
    void consultaAusenteYBusquedaRecortada() {
        when(source.obtener("ausente")).thenReturn(Optional.empty());
        assertThat(service.obtener("ausente")).isNull();
        when(source.buscar("Ana")).thenReturn(java.util.List.of(trabajador(LocalDate.of(2020, 1, 1), "Ventas")));
        assertThat(service.buscar("  Ana  ")).hasSize(1);
        verify(source).buscar("Ana");
        when(source.resumen(LocalDate.of(2026, 12, 14))).thenReturn(new TrabajadorSourcePort.Resumen(12, 4, 3));
        assertThat(service.resumen().incompletos()).isEqualTo(3);
    }

    private Trabajador trabajador(LocalDate ingreso, String procedencia) {
        return new Trabajador("1", "DEMO-001", "Ana", "Andes", "Ventas", ingreso, procedencia);
    }
}
