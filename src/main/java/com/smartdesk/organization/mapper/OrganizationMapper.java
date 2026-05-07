package com.smartdesk.organization.mapper;

import com.smartdesk.organization.dto.CreateOrganizationRequest;
import com.smartdesk.organization.dto.OrganizationResponse;
import com.smartdesk.organization.entity.Organization;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct mapper for Organization entity conversions.
 */
@Mapper(componentModel = "spring")
public interface OrganizationMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    Organization toEntity(CreateOrganizationRequest request);

    OrganizationResponse toResponse(Organization organization);

    List<OrganizationResponse> toResponseList(List<Organization> organizations);

}
