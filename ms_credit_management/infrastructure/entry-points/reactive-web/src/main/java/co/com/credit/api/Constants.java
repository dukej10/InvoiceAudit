package co.com.credit.api;

import lombok.experimental.UtilityClass;

@UtilityClass
public class Constants {

    public static final String CLIENTID_PARAM = "clientId";

    public static final String MESSAGE_ID = "message-id";

    public static final String MESSAGE_ID_REGEX =
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$";

    public static final String STATE_PARAM = "state";

    public static final String STATE_REGEX =
            "^(true|false)$";

    public static final String AMOUNT_PARAM = "amount";

    public static final String AMOUNT_REGEX =
            "^\\d+(\\.\\d{1,2})?$";

    public static final String EVENTTYPE_PARAM = "type";

    public static final String EVENTTYPE_REGEX =
            "^(CREDIT_CREATED|CREDIT_UPDATED|CREDIT_CLOSED)$";

    public static final String STATUS_PARAM = "status";

    public static final String STATUS_REGEX =
            "^(PROCESSED|FAILED)$";
}
