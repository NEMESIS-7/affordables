package org.reynolds.uniaffordables.modules.user.mappers;

import org.mapstruct.Mapper;
import org.reynolds.uniaffordables.modules.user.dto.UserDto;
import org.reynolds.uniaffordables.modules.user.models.Users;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto entityToDto(Users user);

    Users dtoToEntity(UserDto userDto);
}
