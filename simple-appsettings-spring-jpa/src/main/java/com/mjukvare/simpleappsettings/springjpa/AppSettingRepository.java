package com.mjukvare.simpleappsettings.springjpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for AppSetting entities.
 * Includes JpaSpecificationExecutor for dynamic query building.
 */
@Repository
public interface AppSettingRepository extends JpaRepository<AppSettingEntity, String>,
                                              JpaSpecificationExecutor<AppSettingEntity> {
}
