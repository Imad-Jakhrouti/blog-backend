package io.novelis.blogplatform.user.mapper;


import io.novelis.blogplatform.user.dto.UserResponse;
import io.novelis.blogplatform.user.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User user);
}
