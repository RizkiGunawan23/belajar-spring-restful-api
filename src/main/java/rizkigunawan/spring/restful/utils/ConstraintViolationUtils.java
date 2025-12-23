package rizkigunawan.spring.restful.utils;

import java.util.Arrays;
import java.util.TreeMap;

import jakarta.validation.ConstraintViolation;
import rizkigunawan.spring.restful.common.error.ErrorCode;

public class ConstraintViolationUtils {

    public static ErrorCode resolvePayloadErrorCode(ConstraintViolation<?> violation) {
        return violation.getConstraintDescriptor()
            .getPayload()
            .stream()
            .map(Class::getDeclaredFields)
            .flatMap(Arrays::stream)
            .findFirst()
            .map(f -> {
                try {
                    return (ErrorCode) f.get(null);
                } catch (Exception e) {
                    return ErrorCode.INVALID_FIELD;
                }
            })
            .orElse(ErrorCode.INVALID_FIELD);
    }


    public static TreeMap<String, Object> extractDetails(ConstraintViolation<?> violation) {
        TreeMap<String, Object> details = new TreeMap<>();

        violation.getConstraintDescriptor().getAttributes().forEach((key, value) -> {
            if (!key.equals("message") && !key.equals("groups") && !key.equals("payload")) {
                details.put(key, value);
            }
        });

        details.put("rejected", violation.getInvalidValue());
        return details;
    }

}
