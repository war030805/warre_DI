package be.kdg.java.listeners.http.request.handeler;

import be.kdg.java.dependecy.ComponentMaker;
import be.kdg.java.listeners.http.request.data.HttpRequest;
import be.kdg.java.listeners.http.request.data.RequestMethod;
import be.kdg.java.listeners.http.response.HttpResponse;
import io.github.classgraph.MethodInfo;

import java.lang.reflect.InvocationTargetException;

public abstract class HttpHandeler {
    protected RequestMethod requestMethod;
    protected ComponentMaker headClass;
    protected MethodInfo methodInfo;
    protected Class<?> bodyParam;

    public HttpHandeler(RequestMethod requestMethod, ComponentMaker headClass, MethodInfo methodInfo, Class<?> bodyParam) {
        this.requestMethod = requestMethod;
        this.headClass = headClass;
        this.methodInfo = methodInfo;
        this.bodyParam = bodyParam;
    }

    public abstract HttpResponse activate(HttpRequest httpRequest) throws InvocationTargetException, IllegalAccessException;
}
