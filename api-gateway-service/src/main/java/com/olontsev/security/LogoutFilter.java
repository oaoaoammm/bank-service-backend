package com.olontsev.security;

import com.olontsev.entities.BlacklistedToken;
import com.olontsev.repositories.BlackListRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class LogoutFilter extends OncePerRequestFilter {

    private final BlackListRepository _blackListRepository;

    public LogoutFilter(BlackListRepository blackListRepository) {
        _blackListRepository = blackListRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) {
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            _blackListRepository.save(new BlacklistedToken(token));

            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return (!request.getServletPath().equals("/auth/logout"));
    }
}
