package be.kdg.java.components;

import be.kdg.java.annotations.RequestBody;
import be.kdg.java.annotations.controller.RestController;
import be.kdg.java.annotations.requestMapping.RequestMapping;
import be.kdg.java.listeners.http.request.data.RequestMethod;

@RestController
@RequestMapping(path = "/api/test")
public class HttpInput {

    @RequestMapping(method = RequestMethod.PUT, path = "/hallo")
    public Hallo hall(
            @RequestBody Hallo hallo
    ) {
        hallo.addHallo(" hallo terug");
        return hallo;
    }

}
