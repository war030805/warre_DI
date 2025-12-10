package be.kdg.java.dependency;

import be.kdg.java.classInfo.AutoWarredClassInfo;

public interface ComponentMaker {
    Object makeObject();

    String getName();

    Class<?> loadClass();

    AutoWarredClassInfo getClassInfo();
}
