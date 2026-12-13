package vn.edu.ute.nckh.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
public class SecurityUser implements UserDetails {

    private final Long id;
    private final String username;
    private final String password;
    private final String hoTen;
    private final String email;
    private final String maKhoa;
    private final String primaryRole;
    private final boolean active;
    private final Set<String> roles;
    private final Set<GrantedAuthority> authorities;

    public SecurityUser(
            Long id,
            String username,
            String password,
            String hoTen,
            String email,
            String maKhoa,
            String primaryRole,
            boolean active,
            Set<String> roles
    ) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.hoTen = hoTen;
        this.email = email;
        this.maKhoa = maKhoa;
        this.primaryRole = primaryRole;
        this.active = active;
        this.roles = Set.copyOf(roles);
        this.authorities = roles.stream()
                .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean hasRole(String role) {
        return roles.contains(role);
    }

    public boolean hasAnyRole(String... checkRoles) {
        for (String r : checkRoles) {
            if (roles.contains(r)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return active;
    }

    @Override
    public boolean isAccountNonLocked() {
        return active;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return active;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}
