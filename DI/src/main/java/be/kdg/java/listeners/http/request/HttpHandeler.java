package be.kdg.java.listeners.http.request;

import be.kdg.java.dependecy.ComponentMaker;
import io.github.classgraph.MethodInfo;

public record HttpHandeler(RequestMethod requestMethod, String path, ComponentMaker headClass, MethodInfo methodInfo) {

}
