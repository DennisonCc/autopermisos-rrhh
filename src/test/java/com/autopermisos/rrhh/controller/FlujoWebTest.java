package com.autopermisos.rrhh.controller;

import com.autopermisos.rrhh.domain.EstadoPermiso;
import com.autopermisos.rrhh.repository.PermisoRepository;
import com.autopermisos.rrhh.trabajadores.*;
import java.time.LocalDate;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;
import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class FlujoWebTest {
    @Autowired MockMvc mvc;
    @Autowired PermisoRepository permisos;
    @Autowired TrabajadorRepository trabajadores;

    @BeforeEach
    void datos() {
        permisos.deleteAll(); trabajadores.deleteAll();
        trabajadores.save(new Trabajador("T-1", "ID-1", "Ana Pérez", "Andes", "Ventas", LocalDate.of(2020,1,1), "Administración"));
    }

    @Test
    void loginBusquedaBorradorEdicionYCancelacionEnUnaSesion() throws Exception {
        MvcResult login = mvc.perform(formLogin().user("analista").password("DemoRRHH2026!"))
                .andExpect(redirectedUrl("/inicio")).andReturn();
        MockHttpSession sesion = (MockHttpSession) login.getRequest().getSession(false);
        mvc.perform(get("/inicio").session(sesion)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Trabajadores registrados")));
        mvc.perform(get("/trabajadores").param("q", "Ana").session(sesion)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Ana Pérez")));
        mvc.perform(get("/permisos/nuevo").param("trabajador", "T-1").session(sesion))
                .andExpect(status().isOk()).andExpect(result -> assertThat(
                        ((com.autopermisos.rrhh.dto.PermisoRequest) result.getModelAndView().getModel().get("solicitud"))
                                .nombreTrabajador()).isEqualTo("Ana Pérez"));
        MvcResult creado = mvc.perform(post("/permisos").session(sesion).with(csrf())
                        .param("trabajadorIdExterno", "T-1").param("nombreTrabajador", "Ana Pérez")
                        .param("empresaActualCodigo", "EMP-01").param("areaActualCodigo", "AREA-VEN")
                        .param("fechaIngreso", "2020-01-01").param("areaProcedenciaCodigo", "AREA-ADM"))
                .andExpect(status().is3xxRedirection()).andReturn();
        String ruta = creado.getResponse().getRedirectedUrl();
        mvc.perform(get(ruta).session(sesion)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Editar borrador")));
        mvc.perform(get(ruta + "/editar").session(sesion)).andExpect(status().isOk());
        mvc.perform(post(ruta).session(sesion).with(csrf())
                        .param("trabajadorIdExterno", "T-1").param("nombreTrabajador", "Ana Actualizada")
                        .param("empresaActualCodigo", "EMP-01").param("areaActualCodigo", "AREA-VEN")
                        .param("fechaIngreso", "2020-01-01"))
                .andExpect(redirectedUrl(ruta));
        mvc.perform(post(ruta + "/cancelar").session(sesion).with(csrf())).andExpect(redirectedUrl(ruta));
        mvc.perform(get(ruta).session(sesion)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Ana Actualizada")))
                .andExpect(content().string(containsString("Solicitud cancelada")))
                .andExpect(content().string(not(containsString("Editar borrador"))));
        mvc.perform(get(ruta + "/editar").session(sesion)).andExpect(status().isConflict());
        assertThat(permisos.findAll().getFirst().getEstado()).isEqualTo(EstadoPermiso.CANCELADO);
    }

    @Test @WithMockUser(roles="ANALISTA_RRHH")
    void validacionDelFormularioConservaLosDatosYNoPersiste() throws Exception {
        mvc.perform(post("/permisos").with(csrf()).param("nombreTrabajador", "Ana").param("fechaIngreso", "2999-01-01"))
                .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("solicitud", "trabajadorIdExterno", "fechaIngreso"))
                .andExpect(content().string(containsString("Revisa los campos señalados")));
        assertThat(permisos.count()).isZero();
    }

    @Test @WithMockUser(roles="RESPONSABLE_RRHH")
    void listadoVacioYRecursosInexistentesSeMuestranEnHtml() throws Exception {
        mvc.perform(get("/permisos")).andExpect(status().isOk())
                .andExpect(content().string(containsString("No hay permisos para este filtro")));
        mvc.perform(get("/permisos/999999")).andExpect(status().isNotFound())
                .andExpect(content().string(containsString("No se pudo completar la operación")));
        mvc.perform(get("/permisos/nuevo").param("trabajador", "ausente")).andExpect(status().isNotFound());
    }
}
