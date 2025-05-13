package com.bootcamp.urbanbazaar.security;

import com.bootcamp.urbanbazaar.entity.user.User;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;

@Component
@NoArgsConstructor
public class CustomUserDetails implements UserDetails {
    /**
     *
     */
    private static final long serialVersionUID = 1L;

    private String email = null;
    private String password = null;
    private Set<SimpleGrantedAuthority> authorities;
    private boolean accountNonLocked;
    private boolean enabled;

    public CustomUserDetails(User user) {
        email = user.getEmail();
        password = user.getPassword();
        authorities = Collections.singleton(new SimpleGrantedAuthority(user.getRole().getAuthority()));
        this.accountNonLocked = !user.getIsLocked();
        this.enabled = user.getIsActive();
    }


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    } // isDeleted

    @Override
    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }  // isLocked

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // isExpired
    }

    @Override
    public boolean isEnabled() { return enabled; } // isActive
}