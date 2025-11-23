package be.kdg.java.listeners.http.request;

import be.kdg.java.dependecy.ComponentMaker;
import be.kdg.java.listeners.http.request.data.HttpRequest;
import be.kdg.java.listeners.http.request.data.RequestMethod;
import be.kdg.java.listeners.http.response.HttpResponse;
import be.kdg.java.logger.AutoWarredLogger;
import be.kdg.java.parsing.json.GsonParser;
import io.github.classgraph.MethodInfo;

import java.lang.reflect.InvocationTargetException;

public record HttpHandeler(RequestMethod requestMethod, String path, ComponentMaker headClass, MethodInfo methodInfo, Class<?> bodyParam) {
    private static final AutoWarredLogger logger= AutoWarredLogger.getLogger(HttpHandeler.class);
    public String getFullPath() {
        return requestMethod.name() +" " +path;
    }

    public HttpResponse activate(HttpRequest httpRequest) throws InvocationTargetException, IllegalAccessException {
        var headObject = headClass.makeObject();

        if (bodyParam==null) {
            try {
                var object= methodInfo.loadClassAndGetMethod().invoke(headObject);
                if (object instanceof HttpResponse httpResponse) {
                    return httpResponse;
                }

                return HttpResponse.ok(object);
            } catch (Exception e) {
                logger.error(e);
                return HttpResponse.badRequest(e);
            }
        }

        var arg= GsonParser.readJson(httpRequest.body(), bodyParam);

        var object= methodInfo.loadClassAndGetMethod().invoke(headObject, arg);

        if (object instanceof HttpResponse httpResponse) {
            return httpResponse;
        }

        return HttpResponse.ok(object);
    }
}
