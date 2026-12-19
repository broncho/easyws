package org.dromara.easyws.spring;

import org.dromara.easyws.dispatch.ApplicationMessageHandler;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@SpringBootApplication
public class TestApplication {

    public static void main(String[] args) {
        SpringApplication.run(TestApplication.class, args);
    }

    @Bean
    RecordingHandler recordingHandler() {
        return new RecordingHandler();
    }

    public static final class RecordingHandler implements ApplicationMessageHandler {
        private final List<String> contexts = new CopyOnWriteArrayList<>();

        @Override
        public boolean supports(String type) {
            return "echo".equals(type) || "fail".equals(type) || "inspect".equals(type);
        }

        @Override
        public void handle(org.dromara.easyws.dispatch.ApplicationMessageContext context) {
            contexts.add(context.sessionId() + "|" + context.subject() + "|" + context.type() + "|" + context.payload());
            if ("fail".equals(context.type())) {
                throw new IllegalStateException("handler failed");
            }
        }

        public List<String> contexts() {
            return new ArrayList<>(contexts);
        }

        public void clear() {
            contexts.clear();
        }
    }
}
