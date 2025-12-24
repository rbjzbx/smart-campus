package io.sxw.common.until;

import java.util.UUID;

public class Ids {
    public static String jti() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
