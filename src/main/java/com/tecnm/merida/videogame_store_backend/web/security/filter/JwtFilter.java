
package com.tecnm.merida.videogame_store_backend.web.security.filter;

import com.tecnm.merida.videogame_store_backend.web.security.JwtUtil;
import com.tecnm.merida.videogame_store_backend.web.security.SecurityErrorWriter;

import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;

import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;
    private final SecurityErrorWriter securityErrorWriter;

    public JwtFilter(
            JwtUtil jwtUtil,
            UserDetailsService userDetailsService,
            SecurityErrorWriter securityErrorWriter) {

        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
        this.securityErrorWriter = securityErrorWriter;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorization =
                request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authorization == null
                || !authorization.regionMatches(
                true, 0, "Bearer ", 0, 7
        )) {

            filterChain.doFilter(request, response);
            return;
        }

        String jwt = authorization.substring(7).trim();

        try {

            String username = jwtUtil.extractUsername(jwt);

            UserDetails userDetails =
                    userDetailsService.loadUserByUsername(
                            username
                    );

            if (!userDetails.isEnabled()
                    || !userDetails.isAccountNonLocked()
                    || !userDetails.isAccountNonExpired()
                    || !userDetails.isCredentialsNonExpired()) {

                unauthorized(request, response);
                return;
            }

            UsernamePasswordAuthenticationToken authentication =
                    UsernamePasswordAuthenticationToken.authenticated(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

            authentication.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(request)
            );

            SecurityContext context =
                    SecurityContextHolder.createEmptyContext();

            context.setAuthentication(authentication);

            SecurityContextHolder.setContext(context);

        } catch (JwtException
                 | IllegalArgumentException
                 | UsernameNotFoundException e) {

            unauthorized(request, response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void unauthorized(
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        SecurityContextHolder.clearContext();

        securityErrorWriter.write(
                request,
                response,
                HttpStatus.UNAUTHORIZED,
                "Invalid or expired token"
        );
    }
}
