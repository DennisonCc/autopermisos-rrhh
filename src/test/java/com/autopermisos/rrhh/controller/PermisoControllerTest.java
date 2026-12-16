package com.autopermisos.rrhh.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.autopermisos.rrhh.domain.EstadoPermiso;
import com.autopermisos.rrhh.domain.Permiso;
import com.autopermisos.rrhh.repository.PermisoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@WithMockUser(roles = "ANALISTA_RRHH")
@ActiveProfiles("test")
@AutoConfigureMockMvc
@SpringBootTest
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
    void crearDevuelve201LocationYEstadoBorrador() throws Exception {
        MvcResult resultado = mockMvc.perform(post(URL)
                        .with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido("Ana María Pérez", "2019-03-15")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.estado").value("BORRADOR"))
                .andExpect(jsonPath("$.nombreTrabajador").value("Ana María Pérez"))
                .andExpect(jsonPath("$.version").value(0))
                .andReturn();

        long id = objectMapper.readTree(resultado.getResponse().getContentAsString()).get("id").asLong();
        String location = resultado.getResponse().getHeader("Location");
        assertThat(location).isEqualTo(URL + "/" + id);
        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    void listarYConsultarDevuelvenElPermisoCreado() throws Exception {
        MvcResult resultado = mockMvc.perform(post(URL)
                        .with(csrf()).contentType(MediaType.APPLICATION_JSON)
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
                        .with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.detail").value("La solicitud contiene datos inválidos"))
                .andExpect(jsonPath("$.instance").value(URL))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detalles.trabajadorIdExterno").exists())
                .andExpect(jsonPath("$.detalles.nombreTrabajador").exists())
                .andExpect(jsonPath("$.detalles.fechaIngreso").exists());
    }

    @Test
    void consultarPermisoInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get(URL + "/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.instance").value(URL + "/999999"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("No se encontró el permiso con id 999999"));
    }

    @ParameterizedTest
    @EnumSource(value = EstadoPermiso.class, names = {"EMITIDO", "CANCELADO"})
    void cancelarPermisoNoCancelableDevuelve409(EstadoPermiso estado) throws Exception {
        Permiso permiso = guardarPermiso(estado);

        mockMvc.perform(patch(URL + "/{id}/cancelar", permiso.getId()).with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Conflict"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value(
                        "No se puede cancelar un permiso en estado " + estado));
        assertThat(permisoRepository.findById(permiso.getId()).orElseThrow().getEstado()).isEqualTo(estado);
    }

    @ParameterizedTest
    @EnumSource(value = EstadoPermiso.class, names = {"CANCELADO", "EMITIDO", "EN_REVISION"})
    void actualizarPermisoNoEditableDevuelve409(EstadoPermiso estado) throws Exception {
        Permiso permiso = guardarPermiso(estado);

        mockMvc.perform(put(URL + "/{id}", permiso.getId())
                        .with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido("Nombre actualizado", "2020-05-20")))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Conflict"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value(
                        "Solo se puede modificar un permiso en estado BORRADOR; estado actual: " + estado));
        Permiso conservado = permisoRepository.findById(permiso.getId()).orElseThrow();
        assertThat(conservado.getNombreTrabajador()).isEqualTo("Trabajador de prueba");
        assertThat(conservado.getEstado()).isEqualTo(estado);
    }

    @Test
    void actualizarPermisoBorradorDevuelve200() throws Exception {
        Permiso permiso = guardarPermiso(EstadoPermiso.BORRADOR);

        mockMvc.perform(put(URL + "/{id}", permiso.getId())
                        .with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido("Nombre actualizado", "2020-05-20")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(permiso.getId()))
                .andExpect(jsonPath("$.nombreTrabajador").value("Nombre actualizado"))
                .andExpect(jsonPath("$.estado").value("BORRADOR"));
    }

    @Test
    void filtrarPorEstadoDevuelveSoloCoincidenciasOrdenadas() throws Exception {
        Permiso primero = guardarPermiso(EstadoPermiso.BORRADOR);
        guardarPermiso(EstadoPermiso.CANCELADO);
        Permiso ultimo = guardarPermiso(EstadoPermiso.BORRADOR);

        mockMvc.perform(get(URL).param("estado", "BORRADOR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(primero.getId()))
                .andExpect(jsonPath("$[1].id").value(ultimo.getId()));
        mockMvc.perform(get(URL).param("estado", "EMITIDO"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @ParameterizedTest
    @EnumSource(value = EstadoPermiso.class, names = {"BORRADOR", "EN_REVISION"})
    void cancelarPermisoPermitidoPersisteLaBajaLogica(EstadoPermiso estado) throws Exception {
        Permiso permiso = guardarPermiso(estado);
        mockMvc.perform(patch(URL + "/{id}/cancelar", permiso.getId()).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADO"));
        assertThat(permisoRepository.findById(permiso.getId()).orElseThrow().getEstado())
                .isEqualTo(EstadoPermiso.CANCELADO);
    }

    @Test
    void operacionesSobreIdInexistenteDevuelven404() throws Exception {
        mockMvc.perform(put(URL + "/999999")
                        .with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido("Ana María Pérez", "2019-03-15")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No se encontró el permiso con id 999999"));
        mockMvc.perform(patch(URL + "/999999/cancelar").with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No se encontró el permiso con id 999999"));
    }

    @Test
    void parametrosInvalidosDevuelvenProblemDetail400() throws Exception {
        mockMvc.perform(get(URL).param("estado", "OTRO"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("El parámetro 'estado' no tiene un valor válido"));
        mockMvc.perform(get(URL + "/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El parámetro 'id' no tiene un valor válido"));
    }

    @Test
    void jsonMalformadoDevuelveProblemDetail400() throws Exception {
        mockMvc.perform(post(URL).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{no es json}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("El cuerpo de la solicitud no es válido"))
                .andExpect(jsonPath("$.instance").value(URL));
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
