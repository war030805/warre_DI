package be.kdg.java.test;

import be.kdg.java.logger.LogConfigure;
import be.kdg.java.storage.Storage;
import be.kdg.java.value.ValueStorage;
import io.github.classgraph.ClassGraph;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestInstanceFactory;
import org.junit.jupiter.api.extension.TestInstanceFactoryContext;

public class AutoWarredTestExtension implements BeforeAllCallback, TestInstanceFactory {

    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(AutoWarredTestExtension.class);

    private static final String CONTEXT_KEY = "LION_CONTEXT";


    @Override
    public void beforeAll(ExtensionContext context) {

        ValueStorage.getInstance().read(context.getTestClass().orElseThrow(() -> new IllegalStateException("No class found in test context")));
        try (var scanResult = new ClassGraph()
                .enableClassInfo()
                .enableAnnotationInfo()
                .enableFieldInfo()
                .enableMethodInfo()
                .acceptPackages()
                .scan()) {

            LogConfigure.configure();
            var storage = new Storage(scanResult);
            // In JUnit-store steken zodat we hem later terugvinden
            context.getRoot().getStore(NAMESPACE).put(CONTEXT_KEY, storage);
        }
    }

    @Override
    public Object createTestInstance(TestInstanceFactoryContext factoryContext,
                                     ExtensionContext extensionContext) {

        Class<?> testClass = factoryContext.getTestClass();
        Storage storage = getStorage(extensionContext);


        // Testclass wordt gemaakt met DI beans als constructor-args
        return storage.makeObject(testClass.getName());
    }

    public Storage getStorage(ExtensionContext context) {
        return context.getRoot().getStore(NAMESPACE)
                .get(CONTEXT_KEY, Storage.class);
    }
}