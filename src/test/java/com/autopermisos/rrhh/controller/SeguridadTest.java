package com.autopermisos.rrhh.controller;

import java.time.LocalDate;
import com.autopermisos.rrhh.trabajadores.*;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties="app.security.username=analista") @AutoConfigureMockMvc @ActiveProfiles("test")
class SeguridadTest {
    @Autowired MockMvc mvc;
    @Autowired TrabajadorRepository trabajadores;

    @Test
    void ningunaPantallaLaboralEsPublica() throws Exception {
        for (String url : new String[]{"/inicio","/trabajadores","/permisos","/api/v1/permisos","/swagger-ui.html"})
            mvc.perform(get(url)).andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/login"));
    }

    @Test @WithMockUser(roles="OTRO")
    void unRolAjenoNoAccedeNiALaApi() throws Exception {
        for (String url : new String[]{"/inicio","/trabajadores","/permisos","/api/v1/permisos"})
            mvc.perform(get(url)).andExpect(status().isForbidden());
    }

    @Test @WithMockUser(roles="ANALISTA_RRHH")
    void ningunaEscrituraAceptaCsrfAusenteOIncorrecto() throws Exception {
        for (String url : new String[]{"/permisos","/permisos/1/cancelar","/api/v1/permisos","/logout"})
            mvc.perform(post(url)).andExpect(status().isForbidden());
        mvc.perform(post("/permisos").header("X-XSRF-TOKEN", "invalido"))
                .andExpect(status().isForbidden());
    }

    @Test @WithMockUser(roles="ANALISTA_RRHH")
    void encabezadoDeSwaggerValidaElTokenDeLaCookie() throws Exception {
        var pagina = mvc.perform(get("/permisos/nuevo")).andExpect(status().isOk()).andReturn();
        String cookieHeader = pagina.getResponse().getHeaders("Set-Cookie").stream()
                .filter(value -> value.startsWith("XSRF-TOKEN=")).findFirst().orElseThrow();
        Cookie token = new Cookie("XSRF-TOKEN", cookieHeader.split(";", 2)[0].substring("XSRF-TOKEN=".length()));
        mvc.perform(post("/api/v1/permisos").cookie(token).header("X-XSRF-TOKEN", token.getValue())
                        .contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.title").value("Bad Request"));
    }

    @Test @WithMockUser(roles="ANALISTA_RRHH")
    void nombresSeEscapanYLaBusquedaNoEjecutaSql() throws Exception {
        trabajadores.save(new Trabajador("XSS-1", "ID-XSS", "<script>alert(1)</script>", "Andes", "Ventas", LocalDate.of(2020,1,1), "Ventas"));
        try {
            mvc.perform(get("/trabajadores/XSS-1")).andExpect(status().isOk())
                    .andExpect(content().string(containsString("&lt;script&gt;")))
                    .andExpect(content().string(not(containsString("<script>"))));
            mvc.perform(get("/trabajadores").param("q", "' OR 1=1 --"))
                    .andExpect(status().isOk()).andExpect(model().attribute("resultados", empty()));
        } finally { trabajadores.deleteById("XSS-1"); }
    }
}
