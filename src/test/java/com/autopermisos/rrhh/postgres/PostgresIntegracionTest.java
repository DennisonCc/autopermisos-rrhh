package com.autopermisos.rrhh.postgres;

import java.time.LocalDate;
import com.autopermisos.rrhh.trabajadores.*;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Tag("postgres") @ActiveProfiles("test") @AutoConfigureMockMvc @Transactional
@WithMockUser(roles="ANALISTA_RRHH")
@SpringBootTest(properties={"spring.datasource.url=${DB_TEST_URL}", "spring.datasource.username=${DB_USER}",
        "spring.datasource.password=${DB_PASSWORD}","spring.datasource.driver-class-name=org.postgresql.Driver",
        "spring.jpa.hibernate.ddl-auto=validate","spring.flyway.enabled=true"})
class PostgresIntegracionTest {
    @Autowired MockMvc mvc;
    @Autowired Flyway flyway;
    @Autowired TrabajadorRepository trabajadores;

    @Test
    void migracionesYConsultaParametrizadaFuncionanEnPostgres() throws Exception {
        assertThat(flyway.info().current().getVersion().getVersion()).isEqualTo("3");
        trabajadores.saveAndFlush(new Trabajador("PG-1","PG-ID-1","Trabajador PostgreSQL","Empresa","Ventas",LocalDate.of(2020,1,1),"Operaciones"));
        mvc.perform(get("/trabajadores").param("q","PostgreSQL")).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Trabajador PostgreSQL")));
    }

    @Test
    void crudConLocationVersionYReglaDeNegocioEnPostgres() throws Exception {
        var creado=mvc.perform(post("/api/v1/permisos").with(csrf()).contentType("application/json").content("""
                {"trabajadorIdExterno":"PG-1","nombreTrabajador":"Trabajador PG","empresaActualCodigo":"EMP-01",
                 "areaActualCodigo":"AREA-ADM","fechaIngreso":"2020-01-01"}
                """)).andExpect(status().isCreated()).andReturn();
        String ruta=creado.getResponse().getHeader("Location");
        mvc.perform(get(ruta)).andExpect(status().isOk()).andExpect(jsonPath("$.version").value(0));
        mvc.perform(patch(ruta+"/cancelar").with(csrf())).andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADO")).andExpect(jsonPath("$.version").value(1));
        mvc.perform(patch(ruta+"/cancelar").with(csrf())).andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"));
    }
}
