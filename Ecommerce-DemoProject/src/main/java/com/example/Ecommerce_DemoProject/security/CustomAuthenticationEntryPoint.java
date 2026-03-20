package com.example.Ecommerce_DemoProject.security;

import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

        private static final Logger logger =
                LoggerFactory.getLogger(CustomAuthenticationEntryPoint.class);

        private final MessageResolver messageResolver;

        public CustomAuthenticationEntryPoint(MessageResolver messageResolver) {
            this.messageResolver = messageResolver;
        }

        @Override
        public void commence(HttpServletRequest request,
                             HttpServletResponse response,
                             AuthenticationException authException)
                throws IOException {
            logger.warn(
                    "Unauthenticated access: method={} path={} reason={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    authException.getClass().getSimpleName()
            );

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");

            response.getWriter().write("""
        {
            "status": 401,
            "message": "%s"
        }
        """.formatted(messageResolver.getMessage("error.auth.unauthenticated")));
        }
    }
