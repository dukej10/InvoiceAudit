package co.com.credit.dynamodb;

import co.com.credit.dynamodb.helper.TemplateAdapterOperations;
import co.com.credit.dynamodb.models.ProcessedEventEntity;
import co.com.credit.model.credit.ProcessedEvent;
import co.com.credit.model.credit.gateways.ProcessedEventRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;

@Repository
public class ProcessedEventAdapter
        extends TemplateAdapterOperations<
        ProcessedEvent,
        String,
        ProcessedEventEntity>
        implements ProcessedEventRepository {

    private static final String CLIENT_ID_INDEX = "client_id-index";


    public ProcessedEventAdapter(
            DynamoDbEnhancedAsyncClient enhancedClient,
            ObjectMapper mapper) {

        super(
                enhancedClient,
                mapper,
                entity -> mapper.map(entity, ProcessedEvent.class),
                "credit_processed_event"
        );
    }

    @Override
    public Mono<Boolean> existsByMessageId(String messageId) {
        return super.getById(messageId)
                .hasElement();
    }

    @Override
    public Flux<ProcessedEvent> getAllByClientId(String clientId) {

        QueryEnhancedRequest request = QueryEnhancedRequest.builder()
                .queryConditional(
                        QueryConditional.keyEqualTo(
                                Key.builder()
                                        .partitionValue(clientId)
                                        .build()
                        )
                )
                .build();

        return super.queryByIndex(request, CLIENT_ID_INDEX)
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Flux<ProcessedEvent> getAll() {
        return super.scanAll();
    }

}