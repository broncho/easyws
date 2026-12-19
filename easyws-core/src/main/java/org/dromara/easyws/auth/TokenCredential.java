package org.dromara.easyws.auth;

import java.util.Map;

public record TokenCredential(String authorization, Map<String, Object> extras) implements AuthCredential {

    @Override
    public String authType() {
        return "token";
    }
}
