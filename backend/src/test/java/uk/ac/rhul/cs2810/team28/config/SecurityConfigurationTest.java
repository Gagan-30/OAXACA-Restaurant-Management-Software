package uk.ac.rhul.cs2810.team28.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.annotation.web.configurers.ExceptionHandlingConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.cors.CorsConfigurationSource;

import uk.ac.rhul.cs2810.team28.model.user.User;
import uk.ac.rhul.cs2810.team28.repository.user.UserRepository;

class SecurityConfigurationTest {

    private SecurityConfiguration securityConfig;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        securityConfig = new SecurityConfiguration();
        userRepository = mock(UserRepository.class);
    }

    @Test
    void testPasswordEncoderBean() {
        PasswordEncoder encoder = securityConfig.passwordEncoder();
        assertTrue(encoder instanceof BCryptPasswordEncoder);
    }

    @Test
    void testCorsConfigurationSourceBean() {
        CorsConfigurationSource source = securityConfig.corsConfigurationSource();
        assertNotNull(source);
        // We avoid calling getCorsConfiguration(null) as it triggers Spring's internal null-check logic
    }

    @Test
    void testUserDetailsService_UserFound() {
        UserDetailsService userDetailsService = securityConfig.users(userRepository);
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password");
        user.setRole("ADMIN");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");

        assertEquals("testuser", userDetails.getUsername());
        assertEquals("password", userDetails.getPassword());
        assertTrue(userDetails.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void testUserDetailsService_UserNotFound() {
        UserDetailsService userDetailsService = securityConfig.users(userRepository);
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> 
            userDetailsService.loadUserByUsername("unknown"));
    }

    @Test
    void testFilterChain() throws Exception {
        HttpSecurity http = mock(HttpSecurity.class, RETURNS_DEEP_STUBS);
        when(http.csrf(any())).thenReturn(http);
        when(http.cors(any())).thenReturn(http);
        when(http.httpBasic(any())).thenReturn(http);
        when(http.exceptionHandling(any())).thenReturn(http);
        when(http.authorizeHttpRequests(any())).thenReturn(http);
        when(http.headers(any())).thenReturn(http);

        // Captors for Customizers
        ArgumentCaptor<Customizer<CsrfConfigurer<HttpSecurity>>> csrfCaptor = ArgumentCaptor.forClass(Customizer.class);
        ArgumentCaptor<Customizer<ExceptionHandlingConfigurer<HttpSecurity>>> exceptionCaptor = ArgumentCaptor.forClass(Customizer.class);
        ArgumentCaptor<Customizer<AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry>> authCaptor = ArgumentCaptor.forClass(Customizer.class);
        ArgumentCaptor<Customizer<HeadersConfigurer<HttpSecurity>>> headersCaptor = ArgumentCaptor.forClass(Customizer.class);

        securityConfig.filterChain(http);

        // Verify and Trigger CSRF Lambda
        verify(http).csrf(csrfCaptor.capture());
        CsrfConfigurer<HttpSecurity> csrfProps = mock(CsrfConfigurer.class);
        csrfCaptor.getValue().customize(csrfProps);
        verify(csrfProps).disable();

        // Verify and Trigger Exception Handling Lambda
        verify(http).exceptionHandling(exceptionCaptor.capture());
        ExceptionHandlingConfigurer<HttpSecurity> exProps = mock(ExceptionHandlingConfigurer.class);
        exceptionCaptor.getValue().customize(exProps);

        // Now test the inner lambda of exceptionHandling (authenticationEntryPoint)
        ArgumentCaptor<org.springframework.security.web.AuthenticationEntryPoint> entryPointCaptor = ArgumentCaptor.forClass(org.springframework.security.web.AuthenticationEntryPoint.class);
        verify(exProps).authenticationEntryPoint(entryPointCaptor.capture());
        
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        AuthenticationException authException = mock(AuthenticationException.class);
        StringWriter sw = new StringWriter();
        when(response.getWriter()).thenReturn(new PrintWriter(sw));
        
        entryPointCaptor.getValue().commence(request, response, authException);
        verify(response).setStatus(401);
        assertTrue(sw.toString().contains("Unauthorized"));

        // Verify and Trigger Headers Lambda
        verify(http).headers(headersCaptor.capture());
        HeadersConfigurer<HttpSecurity> headerProps = mock(HeadersConfigurer.class);
        headersCaptor.getValue().customize(headerProps);
        
        // Inner lambda for frameOptions
        ArgumentCaptor<Customizer<HeadersConfigurer<HttpSecurity>.FrameOptionsConfig>> frameCaptor = ArgumentCaptor.forClass(Customizer.class);
        verify(headerProps).frameOptions(frameCaptor.capture());
        HeadersConfigurer<HttpSecurity>.FrameOptionsConfig frameConfig = mock(HeadersConfigurer.FrameOptionsConfig.class);
        frameCaptor.getValue().customize(frameConfig);
        verify(frameConfig).sameOrigin();

        // Verify and Trigger AuthorizeHttpRequests Lambda
        verify(http).authorizeHttpRequests(authCaptor.capture());
        AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry authRegistry = 
            mock(AuthorizeHttpRequestsConfigurer.AuthorizationManagerRequestMatcherRegistry.class, RETURNS_DEEP_STUBS);
        authCaptor.getValue().customize(authRegistry);
        // This exercises the huge block of requestMatchers
    }
}
