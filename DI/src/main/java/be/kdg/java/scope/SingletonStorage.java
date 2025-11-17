package be.kdg.java.scope;

import java.util.concurrent.ConcurrentHashMap;

public class SingletonStorage extends ConcurrentHashMap<Class<?>, Object> {
}
