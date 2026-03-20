package com.example.Ecommerce_DemoProject.security;

import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.SignatureException;
import com.example.Ecommerce_DemoProject.repository.BlacklistedTokenRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger =
            LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;
    private final BlacklistedTokenRepository blacklistedTokenRepository;
    private final MessageResolver messageResolver;

    public JwtAuthenticationFilter(
            JwtUtil jwtUtil,
            CustomUserDetailsService userDetailsService,
            BlacklistedTokenRepository blacklistedTokenRepository,
            MessageResolver messageResolver
    ) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
        this.blacklistedTokenRepository = blacklistedTokenRepository;
        this.messageResolver = messageResolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");

        String email = null;
        String token = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            if (blacklistedTokenRepository.existsByToken(token)) {
                logUnauthorized(request, "blacklisted_token");
                writeUnauthorizedResponse(response, "error.token.loggedOut");
                return;
            }

            try {
                email = jwtUtil.extractEmail(token);
            } catch (ExpiredJwtException ex) {
                logUnauthorized(request, "expired_token");
                writeUnauthorizedResponse(response, "error.token.expired");
                return;
            } catch (MalformedJwtException |
                     SignatureException |
                     UnsupportedJwtException |
                     IllegalArgumentException ex) {
                logUnauthorized(request, "invalid_token");
                writeUnauthorizedResponse(response, "error.token.invalid");
                return;
            } catch (JwtException ex) {
                logUnauthorized(request, "invalid_token");
                writeUnauthorizedResponse(response, "error.token.invalid");
                return;
            }
        }
        if (email != null &&
                SecurityContextHolder.getContext().getAuthentication() == null) {

            UserDetails userDetails =
                    userDetailsService.loadUserByUsername(email);

            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
            authToken.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(request)
            );

            SecurityContextHolder.getContext()
                    .setAuthentication(authToken);
            logger.debug(
                    "Authenticated request: method={} path={} principal={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    email
            );
        }

        if (authHeader != null && !authHeader.startsWith("Bearer ")) {
            logUnauthorized(request, "invalid_authorization_header");
            writeUnauthorizedResponse(response, "error.auth.header.invalid");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void writeUnauthorizedResponse(HttpServletResponse response, String messageKey)
            throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("""
                {
                  "status": 401,
                  "message": "%s"
                }
                """.formatted(messageResolver.getMessage(messageKey)));
    }

    private void logUnauthorized(HttpServletRequest request, String reason) {
        logger.warn(
                "JWT authentication rejected: method={} path={} reason={}",
                request.getMethod(),
                request.getRequestURI(),
                reason
        );
    }
}
