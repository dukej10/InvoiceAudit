package co.com.credit.events.mapper;

import co.com.credit.events.dto.CreditEventDTO;
import co.com.credit.model.credit.Credit;
import co.com.credit.model.credit.ProcessedEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EventMapper {
    @Mapping(ignore = true, target = "status")
    @Mapping(ignore = true, target = "processedDate")
    @Mapping(ignore = true, target = "errorMessage")
    ProcessedEvent toModel(CreditEventDTO creditDTO);
}
