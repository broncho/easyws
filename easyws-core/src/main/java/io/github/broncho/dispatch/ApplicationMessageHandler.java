package io.github.broncho.dispatch;

public interface ApplicationMessageHandler {

    boolean supports(String type);

    void handle(ApplicationMessageContext context);
}
