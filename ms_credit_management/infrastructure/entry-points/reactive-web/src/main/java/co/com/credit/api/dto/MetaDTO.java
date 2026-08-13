package co.com.credit.api.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class MetaDTO {

    private  String messageId;

    private String requestDateTime;

    private String message;

    private int statusCode;
}
