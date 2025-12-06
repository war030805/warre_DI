package be.kdg.java.listeners.http.request.handeler;

import be.kdg.java.classInfo.AutoWarredMethodInfo;
import be.kdg.java.dependency.ComponentMaker;
import be.kdg.java.listeners.http.request.data.HttpRequest;
import be.kdg.java.listeners.http.request.data.RequestMethod;
import be.kdg.java.listeners.http.response.HttpResponse;
import be.kdg.java.logger.AutoWarredLogger;
import be.kdg.java.scope.ScopeManager;
import be.kdg.java.scope.Scopes;

import java.lang.reflect.InvocationTargetException;

public abstract class HttpHandeler {
    private static final AutoWarredLogger logger= AutoWarredLogger.getLogger(HttpHandeler.class);

    protected RequestMethod requestMethod;
    protected ComponentMaker headClass;
    protected AutoWarredMethodInfo methodInfo;
    protected Class<?> bodyParamClass;

    public HttpHandeler(RequestMethod requestMethod, ComponentMaker headClass, AutoWarredMethodInfo methodInfo, Class<?> bodyParamClass) {
        this.requestMethod = requestMethod;
        this.headClass = headClass;
        this.methodInfo = methodInfo;
        this.bodyParamClass = bodyParamClass;
    }

    public abstract HttpResponse activate(HttpRequest httpRequest) throws InvocationTargetException, IllegalAccessException;

    protected HttpResponse activate(Object[] args) throws InvocationTargetException, IllegalAccessException {
        var headObject = headClass.makeObject();

        try {
            var object = methodInfo.method().invoke(headObject, args);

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
