package co.com.management.api.dto.response;

public record ResponseDTO<T>(
        MetaDTO meta,
        T data
) {
}
