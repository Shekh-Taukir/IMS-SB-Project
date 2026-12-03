package com.tsTech.practice.IMS_v2.security.filter;

import com.tsTech.practice.IMS_v2.security.entity.UserMst;
import com.tsTech.practice.IMS_v2.security.service.UserMstService;
import com.tsTech.practice.IMS_v2.security.service.internal.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

/// /////////////////////////////////////////////
//
// Name: Jwt Auth Filter
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Dec 01, 2026 || TaukirS (ER 1023 - spring security setup coding)

/// /////////////////////////////////////////////

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserMstService userService;
    private final HandlerExceptionResolver handlerExceptionResolver;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            log.debug("JwtAuthFilter | Authorization filter process started...");
            String authorizationHeader = request.getHeader("Authorization");

            if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                log.debug("JwtAuthFilter | No Authorization header is present");
                filterChain.doFilter(request, response);
                return;
            }
            String token = authorizationHeader.substring(7);

            Long userId = jwtService.getUserIdFromToken(token);
            if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                log.debug("JwtAuthFilter | got a logged in userid");

                UserMst user = userService.loadUserById(userId);
                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                        user,
                        null,
                        user.getAuthorities()
                );
                //setting up the ContextHolder for logged in user that is validated
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }
            filterChain.doFilter(request, response);

        } catch (Exception ex) {
            //Dec 02, 2026 TaukirS (ER 1024 - refresh token and sessions and security authentication) - 3rd argument should be null, to throw the exception properly till global exception handler
            handlerExceptionResolver.resolveException(request, response, null, ex);
        }
    }
}
