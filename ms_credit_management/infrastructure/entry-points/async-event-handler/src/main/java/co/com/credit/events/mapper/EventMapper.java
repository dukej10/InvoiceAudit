package co.com.credit.events.mapper;

import co.com.credit.events.dto.CreditDTO;
import co.com.credit.model.credit.Credit;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EventMapper {
    Credit toModel(CreditDTO creditDTO);
}
