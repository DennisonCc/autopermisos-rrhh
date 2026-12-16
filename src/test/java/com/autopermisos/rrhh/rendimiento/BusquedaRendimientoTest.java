package com.autopermisos.rrhh.rendimiento;

import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.Pattern;
import com.autopermisos.rrhh.trabajadores.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import com.autopermisos.rrhh.seguridad.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("rendimiento")
@ActiveProfiles("test")
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties={"spring.datasource.url=${PERF_DB_URL:jdbc:h2:mem:rendimiento;MODE=PostgreSQL;DB_CLOSE_DELAY=-1}",
                "spring.datasource.driver-class-name=${PERF_DB_DRIVER:org.h2.Driver}",
                "spring.datasource.username=${PERF_DB_USER:sa}","spring.datasource.password=${PERF_DB_PASSWORD:}"})
class BusquedaRendimientoTest {
    @LocalServerPort int port;
    @Autowired TrabajadorRepository repository;
    @Autowired UsuarioRepository usuarios;
    @Autowired PasswordEncoder encoder;
    @Autowired ObjectMapper json;
    @Autowired org.springframework.core.env.Environment entorno;

    @Test
    void cincoUsuariosConCienBusquedasRespondenEnMenosDeDosSegundos() throws Exception {
        repository.deleteAll();
        var datos = new ArrayList<Trabajador>();
        for(int i=0;i<500;i++) datos.add(new Trabajador("CARGA-"+i,"ID-CARGA-"+i,"Carga Trabajador "+i,
                "Empresa "+(i%4),"Operaciones",LocalDate.of(2020,1,1),"Administración"));
        repository.saveAll(datos);
        var clientes = new ArrayList<HttpClient>();
        var pool = Executors.newFixedThreadPool(5);
        try {
            String hash = encoder.encode("PruebaCarga2026!");
            for(int i=0;i<5;i++) {
                String user="carga"+i;
                usuarios.saveAndFlush(new Usuario(user,hash,"ANALISTA_RRHH"));
                HttpClient client=HttpClient.newBuilder().cookieHandler(new CookieManager(null,CookiePolicy.ACCEPT_ALL))
                        .connectTimeout(Duration.ofSeconds(5)).build();
                String login=client.send(HttpRequest.newBuilder(uri("/login")).GET().build(),HttpResponse.BodyHandlers.ofString()).body();
                var token=Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"").matcher(login);
                assertThat(token.find()).isTrue();
                String body="username="+user+"&password=PruebaCarga2026!&_csrf="+URLEncoder.encode(token.group(1),StandardCharsets.UTF_8);
                var auth=client.send(HttpRequest.newBuilder(uri("/login")).header("Content-Type","application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());
                assertThat(auth.statusCode()).isEqualTo(302);
                assertThat(auth.headers().firstValue("location").orElse("")).endsWith("/inicio");
                // El calentamiento queda fuera de la ventana medida.
                for(int j=0;j<3;j++) buscar(client);
                clientes.add(client);
            }
            var inicio=new CountDownLatch(1);
            var futuros=new ArrayList<Future<List<Double>>>();
            for(HttpClient client:clientes) futuros.add(pool.submit(() -> {
                inicio.await(); var tiempos=new ArrayList<Double>();
                for(int n=0;n<20;n++) {
                    long t=System.nanoTime(); buscar(client);
                    tiempos.add((System.nanoTime()-t)/1_000_000.0);
                }
                return tiempos;
            }));
            inicio.countDown();
            var mediciones=new ArrayList<Double>();
            for(var futuro:futuros) mediciones.addAll(futuro.get(60,TimeUnit.SECONDS));
            Collections.sort(mediciones);
            double max=mediciones.getLast(), p95=mediciones.get(94), media=mediciones.stream().mapToDouble(Double::doubleValue).average().orElseThrow();
            boolean postgres=entorno.getProperty("spring.datasource.driver-class-name", "").contains("postgresql");
            Path salida=Path.of("target/rendimiento/"+(postgres ? "resultado-postgres.json" : "resultado.json")); Files.createDirectories(salida.getParent());
            var resultado = new LinkedHashMap<String,Object>(Map.of(
                    "usuariosSimultaneos",5,"solicitudes",100,"trabajadores",500,"base",postgres ? "PostgreSQL" : "H2",
                    "maximoMs",max,"p95Ms",p95,"mediaMs",media,"limiteMs",2000,"errores",0,"cumple",max<2000));
            resultado.put("java",System.getProperty("java.version"));
            resultado.put("sistema",System.getProperty("os.name"));
            resultado.put("procesadores",Runtime.getRuntime().availableProcessors());
            resultado.put("fecha",Instant.now().toString());
            json.writerWithDefaultPrettyPrinter().writeValue(salida.toFile(),resultado);
            assertThat(max).as("Máximo de las 100 consultas HTTP autenticadas").isLessThan(2000.0);
        } finally {
            pool.shutdownNow();
            for(int i=0;i<5;i++) if(usuarios.existsById("carga"+i)) usuarios.deleteById("carga"+i);
        }
    }

    private URI uri(String path) { return URI.create("http://localhost:"+port+path); }

    private void buscar(HttpClient client) throws Exception {
        var response=client.send(HttpRequest.newBuilder(uri("/trabajadores?q=Carga")).timeout(Duration.ofSeconds(5)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("Carga Trabajador");
    }
}
