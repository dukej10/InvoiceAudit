package co.com.credit.api;

import lombok.experimental.UtilityClass;

@UtilityClass
public class Constants {

    public static final String MESSAGE_ID = "message-id";

    public static final String MESSAGE_ID_REGEX =
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$";

}
