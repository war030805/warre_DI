package be.kdg.java.interception.cach;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

//eerst de naam dat je geeft
//dan de klasse
//dan de arguments
//dan het object zelf
public class CacheStorage {
    private final Map<String, Map<Class<?>, Map<List<Object>,Object>>> cash=new ConcurrentHashMap<>();

    public void add(String name,Class<?> clazz,Object[] arguments, Object object) {
        Map<Class<?>, Map<List<Object>, Object>> map = cash.computeIfAbsent(name, _ -> new ConcurrentHashMap<>());

        Map<List<Object>, Object> objects = map.computeIfAbsent(clazz, _ -> new ConcurrentHashMap<>());

        objects.put(Arrays.asList(arguments),object);

        cash.put(name,map);
    }

    public Object get(String name,Class<?> clazz,Object[] arguments) {
        var classMap=cash.get(name);
        if (classMap==null) {
            return null;
        }
        Map<List<Object>,Object> argumentsMap=classMap.get(clazz);
        if (argumentsMap==null) {
            return null;
        }
        return argumentsMap.get(Arrays.asList(arguments));
    }
    public Object addOrGet(String name,Class<?> clazz,Object[] arguments, Object object) {
        var o=get(name,clazz,arguments);

        if (o==null) {
            add(name,clazz,arguments,object);
            return object;
        }

        return o;
    }

    public boolean contains(String name,Class<?> clazz,Object[] arguments) {
        return get(name,clazz,arguments)!=null;
    }
}
