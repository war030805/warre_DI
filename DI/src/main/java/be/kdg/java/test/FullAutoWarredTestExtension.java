package be.kdg.java.test;

import be.wilms.java.listeners.ListenerManager;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

public class FullAutoWarredTestExtension extends AutoWarredTestExtension implements AfterAllCallback {

    @Override
    public void beforeAll(ExtensionContext context) {
        super.beforeAll(context);
        getStorage(context).addAllListeners();
    }

    @Override
    public void afterAll(ExtensionContext context) throws Exception {
        ListenerManager.getInstance().stop();
    }
}