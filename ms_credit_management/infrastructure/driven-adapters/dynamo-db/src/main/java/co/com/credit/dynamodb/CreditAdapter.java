package co.com.credit.dynamodb;

import co.com.credit.dynamodb.helper.TemplateAdapterOperations;
import co.com.credit.dynamodb.models.CreditEntity;
import co.com.credit.model.credit.Credit;
import co.com.credit.model.credit.gateways.CreditRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.services.dynamodb.DynamoDbAsyncClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ExecuteStatementRequest;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.services.dynamodb.model.ExecuteStatementResponse;

import java.math.BigDecimal;
import java.util.List;

@Repository
public class CreditAdapter
        extends TemplateAdapterOperations<Credit, String, CreditEntity>
        implements CreditRepository {

    private final DynamoDbAsyncClient lowLevelClient;

    public CreditAdapter(
            DynamoDbEnhancedAsyncClient enhancedClient,
            DynamoDbAsyncClient lowLevelClient,
            ObjectMapper mapper) {

        super(
                enhancedClient,
                mapper,
                d -> mapper.map(d, Credit.class),
                "credit_client"
        );

        this.lowLevelClient = lowLevelClient;
    }

    @Override
    public Mono<Credit> findByClientId(String clientId) {
        return super.getById(clientId);
    }

    @Override
    public Mono<Credit> findByClientIdAndCreditStateTrue(String clientId) {
        return super.getById(clientId)
                .filter(Credit::getCreditState);
    }

    @Override
    public Mono<Credit> getByClientId(String clientId) {
        return super.getById(clientId);
    }

    @Override
    public Flux<Credit> getAll() {
        return super.scanAll();
    }

    @Override
    public Mono<Credit> saveCredit(Credit credit) {
        return super.save(credit);
    }

    public Mono<List<Credit>> findAllActiveCredits() {
        String stmt = """
                SELECT client_id, amount, event_type, status,
                processed_date, error_message
                FROM "credit_client"
                WHERE credit_state = true
                """;

        return executePartiqlList(stmt);
    }

    public Mono<List<Credit>> findCreditsWithAvailableLimitGreaterThan(
            BigDecimal amount) {

        String stmt = """
                SELECT client_id, amount, event_type, status,
                processed_date, error_message
                FROM "credit_client"
                WHERE current_credit_limit > ?
                """;

        return executePartiqlList(
                stmt,
                AttributeValue.fromN(amount.toPlainString())
        );
    }

    public Mono<List<Credit>> findByStatus(String status) {
        String statement = """
            SELECT client_id, amount, event_type, status,
                   processed_date, error_message
            FROM "credit_processed_event"
            WHERE status = ?
            """;

        return executePartiqlList(
                statement,
                AttributeValue.fromS(status)
        );
    }

    private Mono<List<Credit>> executePartiqlList(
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
                .flatMapIterable(ExecuteStatementResponse::items)
                .map(item -> mapper.map(item, CreditEntity.class))
                .map(entity -> mapper.map(entity, Credit.class))
                .collectList();
    }
}