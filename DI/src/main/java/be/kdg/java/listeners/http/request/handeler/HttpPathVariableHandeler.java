package be.kdg.java.listeners.http.request.handeler;

import be.kdg.java.annotations.PathVariable;
import be.kdg.java.dependecy.ComponentMaker;
import be.kdg.java.exceptions.AutoWarredException;
import be.kdg.java.listeners.http.request.data.HttpRequest;
import be.kdg.java.listeners.http.request.data.RequestMethod;
import be.kdg.java.listeners.http.request.handeler.pathVariable.PathVariableSaver;
import be.kdg.java.listeners.http.request.handeler.pathVariable.StringPathVariableSaver;
import be.kdg.java.listeners.http.request.handeler.pathVariable.VariablePathVariableSaver;
import be.kdg.java.listeners.http.response.HttpResponse;
import be.kdg.java.logger.AutoWarredLogger;
import be.kdg.java.parsing.json.GsonParser;
import io.github.classgraph.MethodInfo;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static be.kdg.java.listeners.http.request.handeler.pathVariable.VariablePathVariableSaver.parsePathVariable;

public class HttpPathVariableHandeler extends HttpHandeler {


    private static final AutoWarredLogger logger = AutoWarredLogger.getLogger(HttpPathVariableHandeler.class);
    private final List<PathVariableSaver> pathVariableSavers;

    /**
     * als null is betekent dat daar de body moet
     */
    private final PathVariableSaver[] parameterVariablePlaces;

    private final int parameterLengt;


    public HttpPathVariableHandeler(RequestMethod requestMethod, ComponentMaker headClass, MethodInfo methodInfo,
                                    Class<?> bodyParam, String path) {
        super(requestMethod, headClass, methodInfo, bodyParam);

        pathVariableSavers = new ArrayList<>();
//        pathVariableSavers= Arrays.stream(path.split("/"))
//                .map(pathVariable -> {
//                    var pathVar=makePathVariable(pathVariable, methodInfo);
//                    return pathVar;
//                })
//                .toList();

        var pathParts = path.split("/");
        for (int i = 0; i < pathParts.length; i++) {
            var pathPart = pathParts[i];
            pathVariableSavers.add(makePathVariable(pathPart, methodInfo, i));
        }

        var reflectiveMethod = methodInfo.loadClassAndGetMethod();

        var parameters = reflectiveMethod.getParameters();
        parameterVariablePlaces = new PathVariableSaver[parameters.length];

        parameterLengt = parameters.length;


        for (int i = 0; i < parameters.length; i++) {
            var parameter = parameters[i];
            var pathVariable = parameter.getAnnotation(PathVariable.class);
            if (pathVariable != null) {
                parameterVariablePlaces[i] = pathVariableSavers.stream()
                        .filter(p -> p instanceof VariablePathVariableSaver)
                        .map(p -> (VariablePathVariableSaver) p)
                        .filter(p -> p.name().equals(parameter.getAnnotation(PathVariable.class).value()))
                        .findFirst()
                        .orElseThrow(AutoWarredException::new);
            }
        }

    }

    private PathVariableSaver makePathVariable(String pathPart, MethodInfo methodInfo, int index) {

        if (!pathPart.startsWith("{") || !pathPart.endsWith("}")) {
            return new StringPathVariableSaver(pathPart, index);
        }

        var var= pathPart.replace("{", "").replace("}", "");
        var reflectiveMethod = methodInfo.loadClassAndGetMethod();

        var parametersWithPath = Arrays.stream(reflectiveMethod.getParameters())
                .filter(parameter -> parameter.getAnnotation(PathVariable.class) != null)
                .filter(parameter -> parameter.getAnnotation(PathVariable.class).value().equals(var))
                .toList();



        if (parametersWithPath.isEmpty()) {
            throw new IllegalArgumentException(pathPart + " is not a valid path parameter.");
        }



        if (parametersWithPath.size() > 1) {
            throw new IllegalArgumentException(pathPart + " has more of the same parameters.");
        }

        var parameter = parametersWithPath.getFirst();

        return new VariablePathVariableSaver(parameter.getType(), parameter.getAnnotation(PathVariable.class).value(), index);
    }


    public boolean fits(HttpRequest httpRequest) {
        var requestMethod = this.requestMethod;

        if (!requestMethod.equals(httpRequest.method())) {
            return false;
        }
        var parts = httpRequest.getUrlParts();

        if (parts.length != pathVariableSavers.size()) {
            return false;
        }


        for (int i = 0; i < pathVariableSavers.size(); i++) {
            var pathVariable = pathVariableSavers.get(i);
            var pathPart = parts[i];
            if (!pathVariable.fits(pathPart)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public HttpResponse activate(HttpRequest httpRequest) throws InvocationTargetException, IllegalAccessException {
        var headObject = headClass.makeObject();

        var args = getArgs(httpRequest);

        try {
            var object = methodInfo.loadClassAndGetMethod().invoke(headObject, args);
            if (object instanceof HttpResponse httpResponse) {
                return httpResponse;
            }

            return HttpResponse.ok(object);
        } catch (Exception e) {
            logger.error(e);
            return HttpResponse.badRequest(e);
        }

    }

    public Object[] getArgs(HttpRequest httpRequest) {
        methodInfo.loadClassAndGetMethod().getParameters();

        var args = new Object[parameterLengt];

        var pathParts = httpRequest.getUrlParts();

        for (int i = 0; i < parameterVariablePlaces.length; i++) {
            var parameter = parameterVariablePlaces[i];
            if (parameter==null) {
                args[i] = GsonParser.readJson(httpRequest.body(), bodyParam);;
                continue;
            }
            var pathPart = pathParts[parameter.getIndex()];

            args[i] = parsePathVariable(pathPart);
        }


        return args;
    }

}
