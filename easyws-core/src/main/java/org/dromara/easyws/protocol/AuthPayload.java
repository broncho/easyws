package org.dromara.easyws.protocol;

import org.dromara.easyws.auth.AuthCredential;

public record AuthPayload(String authType, AuthCredential credential) {
}
