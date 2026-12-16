package com.autopermisos.rrhh.trabajadores;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TrabajadorWebTest {
    @Autowired MockMvc mvc;
    @Autowired TrabajadorRepository repository;

    @BeforeEach
    void datos() {
        repository.deleteAll();
        repository.save(new Trabajador("T-001", "DEMO-001", "Ana Pérez", "Andes", "Ventas",
                LocalDate.of(2020, 3, 15), "Administración"));
        repository.save(new Trabajador("T-002", "DEMO-002", "Luis Gómez", "Andes", "Ventas",
                LocalDate.of(2021, 7, 1), null));
    }

    @Test
    void requiereSesionParaFichaBusquedaYApi() throws Exception {
        for (String ruta : new String[]{"/trabajadores", "/trabajadores/T-001", "/api/v1/permisos"}) {
            mvc.perform(get(ruta)).andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("**/login"));
        }
    }

    @Test
    void loginRenderizaYValidaCredenciales() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Ingresa a tu espacio")));
        mvc.perform(formLogin().user("analista").password("DemoRRHH2026!"))
                .andExpect(authenticated()).andExpect(redirectedUrl("/inicio"));
        mvc.perform(formLogin().user("analista").password("incorrecta"))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/login?error"));
    }

    @Test
    @WithMockUser(roles = "ANALISTA_RRHH")
    void pantallaInicialYBusquedaParcialIdentificacionYCodigo() throws Exception {
        mvc.perform(get("/trabajadores")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Tu consulta empieza aquí")));
        for (String criterio : new String[]{"ana", "DEMO-001", "T-001", "  aNa  "}) {
            mvc.perform(get("/trabajadores").param("q", criterio))
                    .andExpect(status().isOk()).andExpect(model().attribute("resultados", hasSize(1)))
                    .andExpect(content().string(containsString("Ana Pérez")));
        }
    }

    @Test
    @WithMockUser(roles = "ANALISTA_RRHH")
    void sinResultadosYComodinesNoDevuelvenElDirectorio() throws Exception {
        for (String criterio : new String[]{"inexistente", "%", "_"}) {
            mvc.perform(get("/trabajadores").param("q", criterio))
                    .andExpect(status().isOk()).andExpect(model().attribute("resultados", empty()))
                    .andExpect(content().string(containsString("Trabajador no encontrado")));
        }
    }

    @Test
    @WithMockUser(roles = "ANALISTA_RRHH")
    void rechazaBusquedaVaciaYLarga() throws Exception {
        for (String criterio : new String[]{"   ", "a".repeat(101)}) {
            mvc.perform(get("/trabajadores").param("q", criterio))
                    .andExpect(status().isOk()).andExpect(model().attributeExists("error"))
                    .andExpect(model().attributeDoesNotExist("resultados"));
        }
    }

    @Test
    @WithMockUser(roles = "ANALISTA_RRHH")
    void fichaCompletaEIncompletaRenderizan() throws Exception {
        mvc.perform(get("/trabajadores/T-001")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Datos completos")))
                .andExpect(content().string(containsString("15/03/2020")));
        mvc.perform(get("/trabajadores/T-002")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Información pendiente de validación")))
                .andExpect(content().string(containsString("Área de procedencia")));
        mvc.perform(get("/trabajadores/no-existe")).andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Trabajador no encontrado")));
    }

    @Test
    @WithMockUser(roles = "OTRO")
    void otroRolNoAccede() throws Exception {
        mvc.perform(get("/trabajadores")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ANALISTA_RRHH")
    void logoutInvalidaSesionYPostRequiereCsrf() throws Exception {
        mvc.perform(post("/logout")).andExpect(status().isForbidden());
        mvc.perform(logout()).andExpect(unauthenticated()).andExpect(redirectedUrl("/login?logout"));
    }
}
