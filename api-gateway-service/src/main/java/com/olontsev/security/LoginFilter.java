package com.olontsev.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.olontsev.dto.UserDto;
import com.olontsev.repositories.BlackListRepository;
import com.olontsev.services.CustomUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class LoginFilter extends OncePerRequestFilter {

    private final JwtProvider _jwtProvider;
    private final AuthenticationProvider _authProvider;
    private final BlackListRepository _blackListRepository;
    private final PasswordEncoder _passwordEncoder;
    private final CustomUserDetailsService _userDetailsService;

    public LoginFilter(JwtProvider jwtProvider,
                                AuthenticationProvider authProvider,
                                BlackListRepository blackListRepository,
                                PasswordEncoder passwordEncoder,
                                CustomUserDetailsService userDetailsService) {
        _jwtProvider = jwtProvider;
        _authProvider = authProvider;
        _blackListRepository = blackListRepository;
        _passwordEncoder = passwordEncoder;
        _userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws IOException, ServletException {
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null) {
            StringBuffer sb = new StringBuffer();
            String line;
            while ((line = request.getReader().readLine()) != null) {
                sb.append(line);
            }
            String body = sb.toString();
            if (body != null && !body.isEmpty()) {
                ObjectMapper mapper = new ObjectMapper();
                UserDto user = mapper.readValue(body, UserDto.class);
                String login = user.getLogin();
                String pincode = String.valueOf(user.getPincode());
                UserDetails userDetails = _userDetailsService.loadUserByUsername(login);
                Authentication auth = new UsernamePasswordAuthenticationToken(
                        login, pincode, userDetails.getAuthorities());
                if (_passwordEncoder.matches(pincode, userDetails.getPassword())) {
                    auth = _authProvider.authenticate(auth);
                    String jwt = _jwtProvider.generateToken(auth.getName(),
                            auth.getAuthorities()
                                    .stream()
                                    .map(GrantedAuthority::getAuthority)
                                    .collect(Collectors.toList()));
                    response.setHeader("Authorization", "Bearer " + jwt);
                    return;
                } else {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    return;
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getServletPath().equals("/auth/login");
    }
}