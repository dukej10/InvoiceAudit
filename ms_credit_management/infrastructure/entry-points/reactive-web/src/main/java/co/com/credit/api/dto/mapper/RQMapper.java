package co.com.credit.api.dto.mapper;

import co.com.credit.api.dto.CreditDTO;
import co.com.credit.api.dto.EventQueryParams;
import co.com.credit.api.dto.ProcessedEventDTO;
import co.com.credit.model.credit.Credit;
import co.com.credit.model.credit.EventFilter;
import co.com.credit.model.credit.ProcessedEvent;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RQMapper {
    Credit toModel(CreditDTO creditDTO);
    CreditDTO toDTO(Credit credit);
    ProcessedEventDTO toDTO(ProcessedEvent processedEvent);
    EventFilter toModel(EventQueryParams eventQueryParams);
}
