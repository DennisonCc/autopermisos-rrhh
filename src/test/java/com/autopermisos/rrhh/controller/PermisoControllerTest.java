package com.autopermisos.rrhh.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.autopermisos.rrhh.domain.EstadoPermiso;
import com.autopermisos.rrhh.domain.Permiso;
import com.autopermisos.rrhh.repository.PermisoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@ActiveProfiles("test")
@AutoConfigureMockMvc
@SpringBootTest
@WithMockUser(username = "analista", roles = "ANALISTA_RRHH")
class PermisoControllerTest {

    private static final String URL = "/api/v1/permisos";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PermisoRepository permisoRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void limpiarBaseDeDatos() {
        permisoRepository.deleteAll();
    }

    @Test
    void crearDevuelve201YEstadoBorrador() throws Exception {
        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido("Ana María Pérez", "2019-03-15")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.estado").value("BORRADOR"))
                .andExpect(jsonPath("$.nombreTrabajador").value("Ana María Pérez"))
                .andExpect(jsonPath("$.version").value(0));
    }

    @Test
    void listarYConsultarDevuelvenElPermisoCreado() throws Exception {
        MvcResult resultado = mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido("María López", "2018-01-10")))
                .andExpect(status().isCreated())
                .andReturn();

        String cuerpo = resultado.getResponse().getContentAsString();
        long id = objectMapper.readTree(cuerpo).get("id").asLong();

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].nombreTrabajador").value("María López"));

        mockMvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.estado").value("BORRADOR"));
    }

    @Test
    void crearConDatosInvalidosDevuelve400() throws Exception {
        String cuerpo = """
                {
                  "trabajadorIdExterno": "",
                  "nombreTrabajador": "",
                  "empresaActualCodigo": "EMP-01",
                  "areaActualCodigo": "AREA-ADM",
                  "fechaIngreso": "2999-01-01"
                }
                """;

        mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detalles.trabajadorIdExterno").exists())
                .andExpect(jsonPath("$.detalles.nombreTrabajador").exists())
                .andExpect(jsonPath("$.detalles.fechaIngreso").exists());
    }

    @Test
    void consultarPermisoInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get(URL + "/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("No se encontró el permiso con id 999999"));
    }

    @Test
    void cancelarPermisoEmitidoDevuelve409() throws Exception {
        Permiso permiso = guardarPermiso(EstadoPermiso.EMITIDO);

        mockMvc.perform(patch(URL + "/{id}/cancelar", permiso.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value(
                        "No se puede cancelar un permiso en estado EMITIDO"));
    }

    @Test
    void actualizarPermisoCanceladoDevuelve409() throws Exception {
        Permiso permiso = guardarPermiso(EstadoPermiso.CANCELADO);

        mockMvc.perform(put(URL + "/{id}", permiso.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido("Nombre actualizado", "2020-05-20")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value(
                        "Solo se puede modificar un permiso en estado BORRADOR; estado actual: CANCELADO"));
    }

    @Test
    void actualizarPermisoBorradorDevuelve200() throws Exception {
        Permiso permiso = guardarPermiso(EstadoPermiso.BORRADOR);

        mockMvc.perform(put(URL + "/{id}", permiso.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido("Nombre actualizado", "2020-05-20")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(permiso.getId()))
                .andExpect(jsonPath("$.nombreTrabajador").value("Nombre actualizado"))
                .andExpect(jsonPath("$.estado").value("BORRADOR"));
    }

    private String jsonValido(String nombre, String fechaIngreso) {
        return """
                {
                  "trabajadorIdExterno": "T-00123",
                  "nombreTrabajador": "%s",
                  "empresaActualCodigo": "EMP-02",
                  "areaActualCodigo": "AREA-OPE",
                  "fechaIngreso": "%s",
                  "areaProcedenciaCodigo": "AREA-ADM"
                }
                """.formatted(nombre, fechaIngreso);
    }

    private Permiso guardarPermiso(EstadoPermiso estado) {
        Permiso permiso = new Permiso();
        permiso.setTrabajadorIdExterno("T-00999");
        permiso.setNombreTrabajador("Trabajador de prueba");
        permiso.setEmpresaActualCodigo("EMP-01");
        permiso.setAreaActualCodigo("AREA-ADM");
        permiso.setFechaIngreso(LocalDate.of(2020, 1, 15));
        permiso.setEstado(estado);
        return permisoRepository.save(permiso);
    }
}
