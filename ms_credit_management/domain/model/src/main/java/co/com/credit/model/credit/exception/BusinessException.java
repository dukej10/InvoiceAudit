package co.com.credit.model.credit.exception;

public class BusinessException extends  RuntimeException{
    private final BusinessErrorMessage errorMessage;

    public BusinessException(BusinessErrorMessage errorMessage) {

        super(errorMessage.getMessage());
        this.errorMessage = errorMessage;
    }
}
