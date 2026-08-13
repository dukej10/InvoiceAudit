package co.com.credit.api.dto;

public record ResponseDTO<T>(
        MetaDTO meta,
        T data
) {
}
