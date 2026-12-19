package org.dromara.easyws.example;

import org.dromara.easyws.dispatch.ApplicationMessageContext;
import org.dromara.easyws.dispatch.ApplicationMessageHandler;
import org.dromara.easyws.send.EasyWsMessenger;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class EchoMessageHandler implements ApplicationMessageHandler {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss XXX");

    private final ObjectProvider<EasyWsMessenger> messenger;
    private final JsonMapper json = JsonMapper.builder().build();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "easyws-example-delay");
        thread.setDaemon(true);
        return thread;
    });

    public EchoMessageHandler(ObjectProvider<EasyWsMessenger> messenger) {
        this.messenger = messenger;
    }

    @Override
    public boolean supports(String type) {
        return "echo".equals(type);
    }

    @Override
    public void handle(ApplicationMessageContext context) {
        messenger.getObject().sendToSession(context.sessionId(), "echo", context.payload());
        String sessionId = context.sessionId();
        scheduler.schedule(() -> {
            ObjectNode payload = json.createObjectNode();
            payload.put("text", "来自服务端消息 " + OffsetDateTime.now().format(TIME));
            messenger.getObject().sendToSession(sessionId, "echo", payload);
        }, 3, TimeUnit.SECONDS);
    }
}
