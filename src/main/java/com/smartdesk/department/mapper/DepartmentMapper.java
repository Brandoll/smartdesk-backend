package com.smartdesk.department.mapper;

import com.smartdesk.department.dto.DepartmentResponse;
import com.smartdesk.department.entity.Department;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct mapper for Department entity conversions.
 */
@Mapper(componentModel = "spring")
public interface DepartmentMapper {

    @Mapping(source = "organization.id", target = "organizationId")
    DepartmentResponse toResponse(Department department);

    List<DepartmentResponse> toResponseList(List<Department> departments);

}
