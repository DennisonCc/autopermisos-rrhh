package com.autopermisos.rrhh.trabajadores;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test") @WithMockUser(roles="ANALISTA_RRHH")
class FuenteNoDisponibleTest {
    @Autowired MockMvc mvc;
    @MockitoBean TrabajadorSourcePort fuente;

    @Test
    void busquedaYFichaComunicanLaCaidaSinExponerElErrorTecnico() throws Exception {
        when(fuente.buscar("Ana")).thenThrow(new DataAccessResourceFailureException("detalle interno JDBC"));
        when(fuente.obtener("1")).thenThrow(new DataAccessResourceFailureException("detalle interno JDBC"));
        for (String url : new String[]{"/trabajadores?q=Ana", "/trabajadores/1"})
            mvc.perform(get(url)).andExpect(status().isServiceUnavailable())
                    .andExpect(content().string(containsString("no está disponible")))
                    .andExpect(content().string(org.hamcrest.Matchers.not(containsString("detalle interno JDBC"))));
    }
}
