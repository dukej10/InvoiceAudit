package co.com.credit.config;

import co.com.credit.model.credit.gateways.ProcessedEventRepository;
import co.com.credit.usecase.credit.ProcessedEventService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;

@Configuration
@ComponentScan(
        basePackages = "co.com.credit.usecase",
        includeFilters = {
                @ComponentScan.Filter(
                        type = FilterType.REGEX,
                        pattern = "^.+UseCase$"
                )
        },
        useDefaultFilters = false
)
public class UseCasesConfig {

    @Bean
    public ProcessedEventService processedEventService(
            ProcessedEventRepository processedEventRepository) {

        return new ProcessedEventService(processedEventRepository);
    }
}