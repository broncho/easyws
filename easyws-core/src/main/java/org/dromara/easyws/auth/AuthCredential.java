package org.dromara.easyws.auth;

import java.util.Map;

public sealed interface AuthCredential permits BasicCredential, TokenCredential {

    String authType();

    Map<String, Object> extras();
}
