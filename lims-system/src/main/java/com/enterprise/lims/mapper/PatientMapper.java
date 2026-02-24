package com.enterprise.lims.mapper;

import com.enterprise.lims.dto.request.PatientRequest;
import com.enterprise.lims.dto.response.PatientResponse;
import com.enterprise.lims.entity.Patient;
import org.mapstruct.*;

/**
 * MapStruct mapper for Patient entity
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PatientMapper {

    @Mapping(target = "fullName", expression = "java(patient.getFullName())")
    @Mapping(target = "age", expression = "java(patient.getAge())")
    PatientResponse toResponse(Patient patient);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "medicalRecordNumber", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    Patient toEntity(PatientRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "medicalRecordNumber", ignore = true)
    void updateEntityFromRequest(PatientRequest request, @MappingTarget Patient patient);
}
