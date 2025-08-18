// package com.join.tab.utils;

// import org.mapstruct.BeanMapping;
// import org.mapstruct.Mapper;
// import org.mapstruct.Mapping;
// import org.mapstruct.MappingTarget;
// import org.mapstruct.NullValuePropertyMappingStrategy;

// import com.join.tab.domain.User;
// import com.join.tab.dto.UserCreateDto;
// import com.join.tab.dto.UserUpdateDto;
// import com.join.tab.dto.UserViewDto;

// @Mapper(componentModel="spring")
// public interface UserMapper {
	
// 	@Mapping(target = "id", ignore = true)
//     @Mapping(target = "createdAt", ignore = true)
//     @Mapping(target = "lastLogin", ignore = true)
//     @Mapping(target = "hashPassword", source = "password")
//     User toEntity(UserCreateDto dto);

// 	@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
//     void updateUserFromDto(UserUpdateDto dto, @MappingTarget User user);

// 	UserViewDto toView(User user);
// }
