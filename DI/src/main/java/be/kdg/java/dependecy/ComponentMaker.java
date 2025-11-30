package be.kdg.java.dependecy;

import be.kdg.java.classInfo.AutoWarredClassInfo;

public interface ComponentMaker {
    Object makeObject();

    String getName();

    Class<?> loadClass();

    AutoWarredClassInfo getClassInfo();
}
