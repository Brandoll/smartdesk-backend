package com.smartdesk.department.repository;

import com.smartdesk.department.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for Department entity operations.
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, UUID> {

    List<Department> findByOrganizationIdAndActiveTrue(UUID organizationId);

    List<Department> findByOrganizationId(UUID organizationId);

}
