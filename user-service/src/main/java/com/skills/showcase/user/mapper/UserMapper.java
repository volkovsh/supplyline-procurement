package com.skills.showcase.user.mapper;

import com.skills.showcase.user.domain.AppUser;
import com.skills.showcase.user.dto.UserResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    UserResponseDto toDto(AppUser user);
}
