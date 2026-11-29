
package com.tecnm.merida.videogame_store_backend.domain.service;

import com.tecnm.merida.videogame_store_backend.persistence.crud.UsuarioCrudRepository;
import com.tecnm.merida.videogame_store_backend.persistence.entity.Usuario;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;

@Service
public class VideogameUserDetailsService
        implements UserDetailsService {

    @Autowired
    private UsuarioCrudRepository usuarioCrudRepository;

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        Usuario usuario = usuarioCrudRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found"
                        )
                );

        return User.withUsername(usuario.getUsername())
                .password(usuario.getContrasena())
                .roles(usuario.getRol())
                .disabled(!Boolean.TRUE.equals(
                        usuario.getEstado()
                ))
                .build();
    }
}
