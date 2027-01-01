package de.oetting.bgp.gamingevent.controller;

import de.oetting.bgp.entities.Player;
import de.oetting.bgp.player.persistence.PlayerRepository;
import de.oetting.bgp.security.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@Configuration
public class TestConfiguration {

    @Autowired
    private PlayerRepository playerRepository;

    @Bean
    public JwtUtil mockJwtUtil() {
        var jwtUtil = Mockito.mock(JwtUtil.class);
        when(jwtUtil.resolveToken(Mockito.any())).thenReturn("JWT_FOR_TESTS");

        var testClaims = createTestClaims();
        when(jwtUtil.resolveClaims(any(HttpServletRequest.class))).thenReturn(testClaims);
        when(jwtUtil.validateClaims(Mockito.any())).thenReturn(true);
        return jwtUtil;
    }

    public Authentication createTestAuthentication() {
        List<String> roles = Arrays.asList("ADMIN", "USER", "OWNER");
        List<GrantedAuthority> authorities = roles.stream().map(SimpleGrantedAuthority::new).collect(Collectors.toList());
        var authentication = new UsernamePasswordAuthenticationToken("JWT_FOR_TESTS", "", authorities);
        authentication.setDetails(createTestClaims());
        return authentication;
    }

    public Claims createTestClaims() {
        var claims = Mockito.mock(Claims.class);
        var roles = Arrays.asList("ADMIN", "USER", "OWNER");
        when(claims.getSubject()).thenReturn(TestDataSetup.TEST_PLAYER_NAME);
        when(claims.get("roles", List.class)).thenReturn(roles);
        var playerId = playerRepository.findByName(TestDataSetup.TEST_PLAYER_NAME).map(Player::getId).orElse(999L);
        when(claims.get("player_id", Long.class)).thenReturn(playerId);
        return claims;
    }
}
