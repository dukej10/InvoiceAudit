package co.com.credit.dynamodb;

import co.com.credit.dynamodb.helper.TemplateAdapterOperations;
import co.com.credit.dynamodb.models.CreditEntity;
import co.com.credit.model.credit.Credit;
import co.com.credit.model.credit.gateways.CreditRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.services.dynamodb.DynamoDbAsyncClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ExecuteStatementRequest;

import java.math.BigDecimal;
import java.util.List;

@Repository
public class CreditAdapter
        extends TemplateAdapterOperations<Credit, String, CreditEntity>
        implements CreditRepository {

    private final DynamoDbAsyncClient lowLevelClient;

    private static final TableSchema<CreditEntity> CREDIT_SCHEMA =
            TableSchema.fromBean(CreditEntity.class);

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

    @Override
    public Flux<Credit> findCreditsWithCurrentCreditLimitGreaterThan(
            BigDecimal amount) {

        String statement = """
            SELECT client_id, current_credit_limit,
                   initial_credit_limit, credit_state,
                   created_date, updated_date
            FROM "credit_client"
            WHERE current_credit_limit > ?
            """;

        return executePartiql(
                statement,
                AttributeValue.fromN(amount.toPlainString())
        );
    }

    @Override
    public Flux<Credit> findByStatus(Boolean status) {
        String statement = """
            SELECT client_id, current_credit_limit,
                   initial_credit_limit, credit_state,
                   created_date, updated_date
            FROM "credit_client"
            WHERE credit_state = ?
            """;

        return executePartiql(
                statement,
                AttributeValue.fromBool(status)
        );
    }

    private Flux<Credit> executePartiql(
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
                .map(entity -> mapper.map(entity, Credit.class));
    }
}