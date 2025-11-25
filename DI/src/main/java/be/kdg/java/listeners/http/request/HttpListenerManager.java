package be.kdg.java.listeners.http.request;

import be.kdg.java.annotations.RequestBody;
import be.kdg.java.annotations.controller.RestController;
import be.kdg.java.annotations.requestMapping.RequestMapping;
import be.kdg.java.classInfo.AutoWarredClassInfo;
import be.kdg.java.classInfo.AutoWarredMethodInfo;
import be.kdg.java.dependecy.DependencyStorage;
import be.kdg.java.listeners.http.request.handeler.HttpFullPathHandeler;
import be.kdg.java.listeners.http.request.handeler.HttpHandeler;
import be.kdg.java.listeners.http.request.handeler.HttpPathVariableHandeler;
import be.kdg.java.storage.ComponentStorage;
import be.kdg.java.value.ValueStorage;

import java.util.stream.Stream;

public abstract class HttpListenerManager {
    public static HttpListener makeHttpListener(ComponentStorage controllers,DependencyStorage dependencyRelations) {
        var listeners= controllers.values()
                .stream()
                .filter(c -> c.hasAnnotation(RestController.class))
                .flatMap(c -> getHttpHandelers(c, dependencyRelations))
                .toList();

        try {
            var port= Integer.parseInt(ValueStorage.getValue("server.port"));

            return new HttpListener(port, listeners);
        } catch (NumberFormatException e) {
            return new HttpListener(8090, listeners);
        }
    }

    private static Stream<HttpHandeler> getHttpHandelers(AutoWarredClassInfo classInfo, DependencyStorage dependencyRelations) {
        return classInfo.getDeclaredMethodInfo()
                .stream()
                .filter(m -> m.hasAnnotation(RequestMapping.class))
                .map(m -> makeHttpHandeler(classInfo, m, dependencyRelations));
    }

    private static HttpHandeler makeHttpHandeler(AutoWarredClassInfo classInfo, AutoWarredMethodInfo methodInfo,
                                                 DependencyStorage dependencyRelations) {

        var headAnnotation= classInfo.loadClass().getAnnotation(RequestMapping.class);
        var headPath= String.join("/", headAnnotation.path());
        var name= classInfo.getName();
        var headClass= dependencyRelations.get(name);

        var reflectiveMethod = methodInfo.loadClassAndGetMethod();

        var annotation=methodInfo.loadClassAndGetMethod().getAnnotation(RequestMapping.class);
        var method= annotation.method();
        var path= String.join("/", annotation.path());

        String fullPath= headPath+ path;

        var bodyParams=methodInfo.getParameterInfo().stream()
                .filter(p -> p.hasAnnotation(RequestBody.class))
                .toList();

        if(bodyParams.size()>1){
            throw new IllegalArgumentException("too many bodys for method "+methodInfo.getName());
        }

        Class<?> methodParameterInfo= null;

        if(!bodyParams.isEmpty()){

            var params= reflectiveMethod.getParameters();
            for (java.lang.reflect.Parameter param : params) {
                if (param.isAnnotationPresent(RequestBody.class)) {
                    methodParameterInfo = param.getType();
                    break;
                }

            }
        }

        if (path.contains("{")) {
            return new HttpPathVariableHandeler(method, headClass,methodInfo,methodParameterInfo, fullPath);
        }
        return new HttpFullPathHandeler(method, headClass, methodInfo, methodParameterInfo, fullPath);
    }

}
