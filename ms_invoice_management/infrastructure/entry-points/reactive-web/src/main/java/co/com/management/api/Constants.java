package co.com.management.api;

import lombok.experimental.UtilityClass;

import java.util.Set;

@UtilityClass
public class Constants {

    public static final String ID_PATH = "id";
    public static final String NUM_PARAM = "num";
    public static final String TYPE_PARAM = "type";
    public static final String PAGE_PARAM = "page";
    public static final String SIZE_PARAM = "size";
    public static final String MESSAGE_ID = "message-id";
    public static final Set<String> PAGINATION_PARAMS = Set.of(Constants.PAGE_PARAM, Constants.SIZE_PARAM);

    public static final String MESSAGE_ID_REGEX =
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$";

}
