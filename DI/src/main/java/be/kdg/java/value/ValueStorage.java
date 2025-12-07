package be.kdg.java.value;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.exceptions.StartupException;
import be.kdg.java.logger.AutoWarredLogger;
import be.kdg.java.value.annotations.Value;
import be.kdg.java.value.exceptions.ValueException;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.util.Properties;

import static be.kdg.java.parsing.data.ParseData.parseToType;

public class ValueStorage {
    private static AutoWarredLogger logger = AutoWarredLogger.getLogger(ValueStorage.class);
    private final Properties properties = new Properties();

    private static ValueStorage instance;

    private ValueStorage() {
    }

    public static ValueStorage getInstance() {
        if (instance == null) {
            instance = new ValueStorage();
        }
        return instance;
    }

    public void read(Class<?> clazz) {
        InputStream inputStream =
                clazz.getResourceAsStream("/application.properties");

        if (inputStream == null) {
            return;
        }
        try {
            properties.load(inputStream);
        } catch (IOException e) {
            throw new StartupException(e);
        }
    }

    public static String getValue(String key) {
        return getInstance().properties.getProperty(key);
    }


    public static void setValues(Object object, AutoWarredClassInfo classInfo) {
        classInfo.methodInfos().stream()
                .filter(m -> m.hasAnnotation(Value.class))
                .forEach(m -> {
                    var valueAnn = m.method().getAnnotation(Value.class);
                    var value = getValue(valueAnn.value());

                    if (value == null) {
                        value = valueAnn.defaultValue();
                    }

                    if (value.isEmpty()) {
                        throw new ValueException(String.format("Value for %s is empty", m));
                    }

                    if (m.parameterInfos().size() > 1) {
                        throw new ValueException("too many parameters for " + m.name() + " in " + classInfo.name());
                    }


                    var paramType = m.method().getParameterTypes()[0];
                    var parseValue = parseToType(value, paramType);

                    try {
                        m.method().invoke(object, parseValue);
                    } catch (IllegalAccessException | InvocationTargetException e) {
                        throw new ValueException(e);
                    }
                });
    }
}
