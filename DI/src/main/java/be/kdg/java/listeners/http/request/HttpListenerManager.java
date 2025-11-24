package be.kdg.java.listeners.http.request;

import be.kdg.java.annotations.RequestBody;
import be.kdg.java.annotations.controller.RestController;
import be.kdg.java.annotations.requestMapping.RequestMapping;
import be.kdg.java.dependecy.DependencyStorage;
import be.kdg.java.listeners.http.request.handeler.HttpFullPathHandeler;
import be.kdg.java.listeners.http.request.handeler.HttpHandeler;
import be.kdg.java.listeners.http.request.handeler.HttpPathVariableHandeler;
import be.kdg.java.storage.ComponentStorage;
import io.github.classgraph.ClassInfo;
import io.github.classgraph.MethodInfo;

import java.util.Arrays;
import java.util.stream.Stream;

public class HttpListenerManager {
    public static HttpListener makeHttpListener(ComponentStorage controllers,DependencyStorage dependencyRelations) {
        var listeners= controllers.values()
                .stream()
                .filter(c -> c.hasAnnotation(RestController.class))
                .flatMap(c -> getHttpHandelers(c, dependencyRelations))
                .toList();
        return new HttpListener(8090, listeners);
    }

    private static Stream<HttpHandeler> getHttpHandelers(ClassInfo classInfo, DependencyStorage dependencyRelations) {
        return classInfo.getDeclaredMethodInfo()
                .stream()
                .filter(m -> m.hasAnnotation(RequestMapping.class))
                .map(m -> makeHttpHandeler(classInfo, m, dependencyRelations));
    }

    private static HttpHandeler makeHttpHandeler(ClassInfo classInfo, MethodInfo methodInfo,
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

        var bodyParams=Arrays.stream(methodInfo.getParameterInfo())
                .filter(p -> p.hasAnnotation(RequestBody.class))
                .toList();

        if(bodyParams.size()>1){
            throw new IllegalArgumentException("too many bodys for method "+methodInfo.getName());
        }

        Class<?> methodParameterInfo= null;

        if(!bodyParams.isEmpty()){
//            var bodyParamInfo = bodyParams.getFirst();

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
