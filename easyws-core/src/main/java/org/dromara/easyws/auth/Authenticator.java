package org.dromara.easyws.auth;

import tools.jackson.databind.JsonNode;

import java.util.Optional;

public interface Authenticator {

    boolean supports(String authType);

    Optional<String> authenticate(JsonNode credential);
}
