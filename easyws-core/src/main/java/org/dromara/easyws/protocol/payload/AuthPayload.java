package org.dromara.easyws.protocol.payload;

import org.dromara.easyws.auth.AuthCredential;

public record AuthPayload(String authType, AuthCredential credential) {
}
