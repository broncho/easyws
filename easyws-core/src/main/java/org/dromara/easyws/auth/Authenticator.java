package org.dromara.easyws.auth;

import java.util.Optional;

public interface Authenticator {

    boolean supports(String authType);

    Optional<AuthUser> authenticate(AuthCredential credential);
}
