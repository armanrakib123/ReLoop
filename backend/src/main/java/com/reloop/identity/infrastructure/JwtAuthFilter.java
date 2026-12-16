package com.reloop.identity.infrastructure;

import com.reloop.common.CurrentUser;
import com.reloop.identity.domain.OrganizationMembership;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final OrganizationMembershipRepository membershipRepository;

    public JwtAuthFilter(JwtService jwtService, OrganizationMembershipRepository membershipRepository) {
        this.jwtService = jwtService;
        this.membershipRepository = membershipRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7).trim();
            try {
                Claims claims = jwtService.parseClaims(token);
                UUID userId = UUID.fromString(claims.getSubject());
                String email = claims.get("email", String.class);
                String fullName = claims.get("fullName", String.class);
                boolean platformAdmin = Boolean.TRUE.equals(claims.get("platformAdmin", Boolean.class));

                String orgIdStr = claims.get("orgId", String.class);
                UUID activeOrgId = orgIdStr != null ? UUID.fromString(orgIdStr) : null;

                @SuppressWarnings("unchecked")
                List<String> roleList = claims.get("roles", List.class);
                Set<String> activeRoles = roleList != null ? new LinkedHashSet<>(roleList) : Set.of();

                String headerOrgId = request.getHeader("X-Organization-Id");
                if (headerOrgId != null && !headerOrgId.isBlank()) {
                    UUID requestedOrgId = UUID.fromString(headerOrgId.trim());
                    List<OrganizationMembership> memberships = membershipRepository
                            .findByUserIdAndOrganizationIdAndActiveTrue(userId, requestedOrgId);
                    if (!memberships.isEmpty() || platformAdmin) {
                        activeOrgId = requestedOrgId;
                        activeRoles = memberships.stream()
                                .map(OrganizationMembership::getRoleCode)
                                .collect(Collectors.toCollection(LinkedHashSet::new));
                    }
                }

                CurrentUser currentUser = new CurrentUser(userId, email, fullName, activeOrgId, activeRoles, platformAdmin);
                List<SimpleGrantedAuthority> authorities = activeRoles.stream()
                        .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                        .collect(Collectors.toList());
                if (platformAdmin) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_PLATFORM_SUPER_ADMIN"));
                }

                var auth = new UsernamePasswordAuthenticationToken(currentUser, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (Exception ignored) {
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }
}
