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
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.DynamoDbAsyncClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ExecuteStatementRequest;

import java.util.List;

@Repository
public class ProcessedEventAdapter
        extends TemplateAdapterOperations<
        ProcessedEvent,
        String,
        ProcessedEventEntity>
        implements ProcessedEventRepository {

    private static final String CLIENT_ID_INDEX = "client_id-index";

    private final DynamoDbAsyncClient lowLevelClient;

    private static final TableSchema<ProcessedEventEntity> CREDIT_SCHEMA =
            TableSchema.fromBean(ProcessedEventEntity.class);


    public ProcessedEventAdapter(
            DynamoDbEnhancedAsyncClient enhancedClient,
            DynamoDbAsyncClient lowLevelClient,
            ObjectMapper mapper) {

        super(
                enhancedClient,
                mapper,
                entity -> mapper.map(entity, ProcessedEvent.class),
                "credit_processed_event"
        );
        this.lowLevelClient = lowLevelClient;

    }

    @Override
    public Mono<Boolean> existsByMessageIdAndStatus(
            String messageId,
            String status) {

        return super.getById(messageId)
                .filter(event -> status.equals(event.getStatus()))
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

    @Override
    public Flux<ProcessedEvent> findByEventType(String eventType) {
        return findByField("event_type", eventType);
    }

    @Override
    public Flux<ProcessedEvent> findByStatus(String status) {
        return findByField("status", status);
    }

    private Flux<ProcessedEvent> findByField(String field, String value) {
        String statement = """
        SELECT message_id, client_id, amount, event_type, status,
        processed_date, error_message
        FROM "credit_processed_event"
        WHERE %s = ?
        """.formatted(field);

        return executePartiql(
                statement,
                AttributeValue.fromS(value)
        );
    }

    private Flux<ProcessedEvent> executePartiql(
            String statement,
            AttributeValue... params) {

        return Mono.fromFuture(
                        lowLevelClient.executeStatement(
                                ExecuteStatementRequest.builder()
                                        .statement(statement)
                                        .parameters(List.of(params))
                                        .consistentRead(true)
                                        .build()
                        )
                )
                .flatMapMany(response ->
                        Flux.fromIterable(response.items())
                )
                .map(CREDIT_SCHEMA::mapToItem)
                .map(entity -> mapper.map(entity, ProcessedEvent.class));
    }

}