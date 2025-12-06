package be.kdg.java.dependency.list;

import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.dependency.ComponentMaker;
import be.kdg.java.dependency.exceptions.ObjectCreationException;

import java.lang.reflect.InvocationTargetException;
import java.util.Collection;
import java.util.List;

public record ListComponentDependencyRelations(
        List<ComponentMaker> componentMakers,
        Class<?> returnType
) implements ComponentMaker {

    @Override
    public Object makeObject() {
        try {


            var objects=componentMakers.stream()
                    .map(ComponentMaker::makeObject)
                    .toList();
            if (returnType.isInterface()) {
                return objects;
            }
            var constructor=returnType.getConstructor(Collection.class);
            return constructor.newInstance(objects);
        } catch (NoSuchMethodException | InvocationTargetException | InstantiationException | IllegalAccessException e) {
            throw new ObjectCreationException(e);
        }
    }

    @Override
    public String getName() {
        return returnType.getName();
    }

    @Override
    public Class<?> loadClass() {
        return returnType;
    }

    @Override
    public AutoWarredClassInfo getClassInfo() {
        return null;
    }
}
