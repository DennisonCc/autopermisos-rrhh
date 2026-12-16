package com.autopermisos.rrhh.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import com.autopermisos.rrhh.domain.*;
import com.autopermisos.rrhh.dto.PermisoRequest;
import com.autopermisos.rrhh.exception.*;
import com.autopermisos.rrhh.repository.PermisoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.data.domain.Sort;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class PermisoServiceTest {
    private final PermisoRepository repo = mock(PermisoRepository.class);
    private final PermisoService service = new PermisoService(repo);

    @Test
    void crearNormalizaDatosYEstableceBorrador() {
        when(repo.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));
        var respuesta = service.crear(solicitud("  "));
        assertThat(respuesta.estado()).isEqualTo(EstadoPermiso.BORRADOR);
        assertThat(respuesta.nombreTrabajador()).isEqualTo("Ana Pérez");
        assertThat(respuesta.trabajadorIdExterno()).isEqualTo("T-1");
        assertThat(respuesta.empresaActualCodigo()).isEqualTo("EMP-01");
        assertThat(respuesta.areaActualCodigo()).isEqualTo("AREA-ADM");
        assertThat(respuesta.areaProcedenciaCodigo()).isNull();
    }

    @Test
    void actualizarBorradorConservaIdentidadYNormalizaProcedencia() {
        Permiso p = permiso(EstadoPermiso.BORRADOR);
        when(repo.findById(1L)).thenReturn(Optional.of(p));
        when(repo.saveAndFlush(p)).thenReturn(p);
        assertThat(service.actualizar(1L, solicitud(" AREA-OPE ")).areaProcedenciaCodigo()).isEqualTo("AREA-OPE");
        assertThat(p.getId()).isEqualTo(1L);
    }

    @ParameterizedTest
    @EnumSource(value = EstadoPermiso.class, names = {"EN_REVISION", "EMITIDO", "CANCELADO"})
    void rechazarEdicionNoEscribeEnElRepositorio(EstadoPermiso estado) {
        when(repo.findById(1L)).thenReturn(Optional.of(permiso(estado)));
        assertThatThrownBy(() -> service.actualizar(1L, solicitud(null))).isInstanceOf(ReglaNegocioException.class);
        verify(repo, never()).saveAndFlush(any());
    }

    @ParameterizedTest
    @EnumSource(value = EstadoPermiso.class, names = {"BORRADOR", "EN_REVISION"})
    void cancelarSoloDesdeEstadosPermitidos(EstadoPermiso estado) {
        Permiso p = permiso(estado);
        when(repo.findById(1L)).thenReturn(Optional.of(p));
        when(repo.saveAndFlush(p)).thenReturn(p);
        assertThat(service.cancelar(1L).estado()).isEqualTo(EstadoPermiso.CANCELADO);
    }

    @ParameterizedTest
    @EnumSource(value = EstadoPermiso.class, names = {"EMITIDO", "CANCELADO"})
    void cancelarEstadoInvalidoNoEscribe(EstadoPermiso estado) {
        when(repo.findById(1L)).thenReturn(Optional.of(permiso(estado)));
        assertThatThrownBy(() -> service.cancelar(1L)).isInstanceOf(ReglaNegocioException.class);
        verify(repo, never()).saveAndFlush(any());
    }

    @Test
    void consultarInexistenteDaErrorDeDominio() {
        when(repo.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.obtener(1L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void listadoDistingueFiltroDeListadoCompleto() {
        when(repo.findAll(any(Sort.class))).thenReturn(List.of(permiso(EstadoPermiso.CANCELADO)));
        when(repo.findByEstado(eq(EstadoPermiso.BORRADOR), any(Sort.class))).thenReturn(List.of());
        assertThat(service.listar(null)).hasSize(1);
        assertThat(service.listar(EstadoPermiso.BORRADOR)).isEmpty();
        when(repo.countByEstado(EstadoPermiso.BORRADOR)).thenReturn(3L);
        assertThat(service.contarBorradores()).isEqualTo(3);
    }

    private Permiso permiso(EstadoPermiso estado) {
        Permiso p = new Permiso(); p.setId(1L); p.setEstado(estado); return p;
    }

    private PermisoRequest solicitud(String procedencia) {
        return new PermisoRequest(" T-1 ", " Ana Pérez ", " EMP-01 ", " AREA-ADM ", LocalDate.of(2020,1,1), procedencia);
    }
}
