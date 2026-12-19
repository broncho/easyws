package org.dromara.easyws.auth;

import java.util.Map;

public record BasicCredential(String username, String password, Map<String, Object> extras) implements AuthCredential {

    @Override
    public String authType() {
        return "basic";
    }
}
