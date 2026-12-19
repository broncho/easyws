package org.dromara.easyws.dispatch;

public interface ApplicationMessageHandler {

    boolean supports(String type);

    void handle(ApplicationMessageContext context);
}
