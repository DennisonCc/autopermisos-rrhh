package com.autopermisos.rrhh.config;

import java.util.function.Supplier;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.*;
import org.springframework.util.StringUtils;

/** Mantiene formularios con token enmascarado y permite el encabezado de Swagger. */
final class BrowserCsrfTokenHandler implements CsrfTokenRequestHandler {
    private final CsrfTokenRequestHandler forms = new XorCsrfTokenRequestAttributeHandler();
    private final CsrfTokenRequestHandler headers = new CsrfTokenRequestAttributeHandler();

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, Supplier<CsrfToken> token) {
        forms.handle(request, response, token);
        token.get();
    }

    @Override
    public String resolveCsrfTokenValue(HttpServletRequest request, CsrfToken token) {
        return (StringUtils.hasText(request.getHeader(token.getHeaderName())) ? headers : forms)
                .resolveCsrfTokenValue(request, token);
    }
}
