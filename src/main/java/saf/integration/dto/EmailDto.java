package saf.integration.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class EmailDto {
    private final Object payload;
    private final Type type;

    public enum Type{REPORT,DATA_DUMP,CLIENT}
}
