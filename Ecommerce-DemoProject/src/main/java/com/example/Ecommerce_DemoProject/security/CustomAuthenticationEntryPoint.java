package com.example.Ecommerce_DemoProject.security;

import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

        private final MessageResolver messageResolver;

        public CustomAuthenticationEntryPoint(MessageResolver messageResolver) {
            this.messageResolver = messageResolver;
        }

        @Override
        public void commence(HttpServletRequest request,
                             HttpServletResponse response,
                             AuthenticationException authException)
                throws IOException {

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
