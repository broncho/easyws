package org.dromara.easyws.protocol;

import tools.jackson.databind.JsonNode;

public record AuthPayload(String authType, JsonNode credential) {
}
