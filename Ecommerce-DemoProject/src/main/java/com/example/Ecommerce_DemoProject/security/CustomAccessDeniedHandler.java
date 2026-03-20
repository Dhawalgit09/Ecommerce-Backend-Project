package com.example.Ecommerce_DemoProject.security;

import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(CustomAccessDeniedHandler.class);

    private final MessageResolver messageResolver;

    public CustomAccessDeniedHandler(MessageResolver messageResolver) {
        this.messageResolver = messageResolver;
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException
    ) throws IOException {
        String principalName = request.getUserPrincipal() != null
                ? request.getUserPrincipal().getName()
                : "anonymous";
        logger.warn(
                "Access denied: method={} path={} principal={}",
                request.getMethod(),
                request.getRequestURI(),
                principalName
        );

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");

        response.getWriter().write("""
                {
                  "status": 403,
                  "message": "%s"
                }
                """.formatted(messageResolver.getMessage("error.access.denied")));
    }
}
