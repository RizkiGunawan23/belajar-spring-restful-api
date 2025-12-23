package rizkigunawan.spring.restful.validation.payload;

import jakarta.validation.Payload;
import rizkigunawan.spring.restful.common.error.ErrorCode;

public class InvalidSizePayload implements Payload {

    public static final ErrorCode CODE = ErrorCode.INVALID_SIZE;
    
}
