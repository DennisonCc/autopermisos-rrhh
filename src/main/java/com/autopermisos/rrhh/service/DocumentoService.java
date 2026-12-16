package com.autopermisos.rrhh.service;

import java.io.ByteArrayOutputStream;

import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.autopermisos.rrhh.domain.EstadoPermiso;
import com.autopermisos.rrhh.domain.Permiso;
import com.autopermisos.rrhh.exception.ReglaNegocioException;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

@Service
public class DocumentoService {

    private final TemplateEngine templateEngine;
    private final PermisoService permisoService;

    public DocumentoService(TemplateEngine templateEngine, PermisoService permisoService) {
        this.templateEngine = templateEngine;
        this.permisoService = permisoService;
    }

    public byte[] generarPdfPermiso(Long permisoId) {
        Permiso permiso = permisoService.obtenerEntidad(permisoId);
        if (permiso.getEstado() != EstadoPermiso.EMITIDO) {
            throw new ReglaNegocioException(
                    "Solo se puede generar el PDF de un permiso emitido; estado actual: " + permiso.getEstado());
        }

        Context contexto = new Context();
        contexto.setVariable("permiso", permiso);
        contexto.setVariable("formatos", permiso.getFormatosOrdenados());
        String html = templateEngine.process("permisos/pdf", contexto);

        try (ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(salida);
            builder.run();
            return salida.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el PDF del permiso", e);
        }
    }
}
