package be.kdg.java.components;

import be.kdg.java.annotations.PathVariable;
import be.kdg.java.annotations.RequestBody;
import be.kdg.java.annotations.controller.RestController;
import be.kdg.java.annotations.requestMapping.RequestMapping;
import be.kdg.java.listeners.http.request.data.RequestMethod;

@RestController
@RequestMapping(path = "/api/test")
public class HttpInput {

//    @RequestMapping(method = RequestMethod.PUT, path = "/{text}/hallo")
//    public Hallo hallo(
//            @PathVariable("text") String text,
//            @RequestBody Hallo hallo
//    ) {
//        hallo.addHallo(text);
//        return hallo;
//    }

    @RequestMapping(method = RequestMethod.PUT, path = "/{ikke}/maak/{text}")
    public Hallo test(
            @RequestBody Hallo hallo,
            @PathVariable("text") String text,
            @PathVariable("ikke") String ikke
    ) {
        hallo.addHallo(text);
        return hallo;
    }

}
