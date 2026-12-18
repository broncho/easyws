package org.dromara.easyws.spring;

import java.nio.file.Files;
import java.nio.file.Path;

final class Keystores {

    private Keystores() {
    }

    static synchronized void ensure() {
        try {
            Path store = Path.of(System.getProperty("java.io.tmpdir"), "easyws-test.p12");
            if (Files.exists(store)) {
                return;
            }
            Path keytool = Path.of(System.getProperty("java.home"), "bin", "keytool");
            Process process = new ProcessBuilder(
                    keytool.toString(),
                    "-genkeypair",
                    "-alias", "easyws",
                    "-keyalg", "RSA",
                    "-keysize", "2048",
                    "-validity", "2",
                    "-storetype", "PKCS12",
                    "-keystore", store.toString(),
                    "-storepass", "changeit",
                    "-keypass", "changeit",
                    "-dname", "CN=localhost"
            ).inheritIO().start();
            if (process.waitFor() != 0) {
                throw new IllegalStateException("keytool failed");
            }
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }
}
