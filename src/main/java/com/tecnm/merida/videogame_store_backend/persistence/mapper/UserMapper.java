package com.tecnm.merida.videogame_store_backend.persistence.mapper;

import com.tecnm.merida.videogame_store_backend.domain.User;
import com.tecnm.merida.videogame_store_backend.persistence.entity.Usuario;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mappings({
            @Mapping(source = "idUsuario", target = "userId"),
            @Mapping(source = "username", target = "username"),
            @Mapping(source = "nombre", target = "name"),
            @Mapping(source = "rol", target = "role"),
            @Mapping(source = "estado", target = "active")
    })
    User toUser(Usuario usuario);

    List<User> toUsers(List<Usuario> usuarios);
}
