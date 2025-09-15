package com.olontsev.security;

import com.olontsev.repositories.BlackListRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class AuthorizationFilter extends OncePerRequestFilter{
    private final JwtProvider _jwtProvider;
    private final BlackListRepository _blackListRepository;

    public AuthorizationFilter(JwtProvider jwtProvider, BlackListRepository blackListRepository) {
        _jwtProvider = jwtProvider;
        _blackListRepository = blackListRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
//        java.util.Enumeration<String> headerNames = request.getHeaderNames();
//        while (headerNames.hasMoreElements()) {
//            String headerName = headerNames.nextElement();
//            System.out.println(headerName + ": " + request.getHeader(headerName));
//        }
        String jwtToken = request.getHeader("Authorization");
        if (jwtToken.startsWith("Bearer ")) {
            jwtToken = jwtToken.replace("Bearer ", "");
            try {
                boolean isBlacklisted = _blackListRepository.existsByToken(jwtToken);
                System.out.println("BLACKLISTED " + String.valueOf(isBlacklisted));
                if (isBlacklisted) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    return;
                }


                if (_jwtProvider.isTokenValid(jwtToken)) {
                    System.out.println("TOKEN IS VALID");
                    String login = _jwtProvider.extractLogin(jwtToken);
                    List<String> roles = _jwtProvider.extractRoles(jwtToken);
                    System.out.println("LOGIN: " + login);
                    List<GrantedAuthority> authorities = roles.stream()
                            .map(role -> new SimpleGrantedAuthority(role.toString()))
                            .collect(Collectors.toList());
                    System.out.println(authorities);
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(login, null, authorities);
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (Exception e) {
                response.setStatus(HttpServletResponse.SC_NOT_ACCEPTABLE);
            }
        }
        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getServletPath().equals("/auth/login");
    }
}
