package org.dromara.easyws.dispatch;

public interface BusinessMessageHandler {

    boolean supports(String type);

    void handle(BusinessMessageContext context);
}
