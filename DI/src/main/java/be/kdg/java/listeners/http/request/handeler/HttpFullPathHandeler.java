package be.kdg.java.listeners.http.request.handeler;

import be.kdg.java.classInfo.AutoWarredMethodInfo;
import be.kdg.java.dependecy.ComponentMaker;
import be.kdg.java.listeners.http.request.data.HttpRequest;
import be.kdg.java.listeners.http.request.data.RequestMethod;
import be.kdg.java.listeners.http.response.HttpResponse;
import be.kdg.java.logger.AutoWarredLogger;
import be.kdg.java.parsing.json.GsonParser;
import be.kdg.java.scope.ScopeManager;
import be.kdg.java.scope.Scopes;

import java.lang.reflect.InvocationTargetException;

public class HttpFullPathHandeler extends HttpHandeler {
    private final String path;

    private static final AutoWarredLogger logger= AutoWarredLogger.getLogger(HttpFullPathHandeler.class);

    public HttpFullPathHandeler(RequestMethod requestMethod, ComponentMaker headClass, AutoWarredMethodInfo methodInfo, Class<?> bodyParam, String path) {
        super(requestMethod, headClass, methodInfo, bodyParam);
        this.path = path;
    }

    public String getFullPath() {
        return requestMethod.name() +" " +path;
    }

    @Override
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

        try {
            var object= methodInfo.loadClassAndGetMethod().invoke(headObject, arg);

            ScopeManager.destroy(Scopes.REQUEST);

            if (object instanceof HttpResponse httpResponse) {
                return httpResponse;
            }


            return HttpResponse.ok(object);
        } catch (Exception e) {
            logger.error(e);
            return HttpResponse.badRequest(e);
        }


    }
}
