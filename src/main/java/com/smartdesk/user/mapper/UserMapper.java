package com.smartdesk.user.mapper;

import com.smartdesk.user.dto.UserResponse;
import com.smartdesk.user.entity.User;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper for converting User entities to response DTOs.
 * The password field is intentionally excluded from all mappings.
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User user);

}
