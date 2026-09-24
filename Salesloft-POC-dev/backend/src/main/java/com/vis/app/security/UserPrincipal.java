package com.vis.app.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public class UserPrincipal implements UserDetails {

    private String username;
    private String password;
    private Long facilityId;
    private Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(String username, String password, Long facilityId, Collection<? extends GrantedAuthority> authorities) {
        this.username = username;
        this.password = password;
        this.facilityId = facilityId;
        this.authorities = authorities;
    }

    public Long getFacilityId() {
        return facilityId;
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
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}