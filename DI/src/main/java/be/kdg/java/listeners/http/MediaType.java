package be.kdg.java.listeners.http;

import be.kdg.java.listeners.http.response.HttpResponseErrorMessage;
import be.kdg.java.parsing.json.GsonParser;
import org.jgrapht.alg.util.Pair;

import java.util.Arrays;
import java.util.function.Function;

import static be.kdg.java.parsing.json.GsonParser.readJson;

public enum MediaType {
    JSON(
            "application/json",
            (p) -> readJson(p.getFirst(),p.getSecond()),
            GsonParser::getJson,
            HttpResponseErrorMessage::parse
    ),
    TEXT(
            "application/text",
            Pair::getFirst,
            (o) -> (String) o,
            Throwable::getMessage
    );

    private final String text;
    private final Function<Pair<String, Class<?>>, Object> toObjectFunction;
    private final Function<Object, String> fromObjectToSting;
    private final Function<Throwable, Object> fromThrowableToObject;

    MediaType(
            String text,
            Function<Pair<String, Class<?>>, Object> toObjectFunction,
            Function<Object, String> fromObjectToSting,
            Function<Throwable, Object> fromThrowableToObject
    ) {
        this.text = text;
        this.toObjectFunction = toObjectFunction;
        this.fromObjectToSting = fromObjectToSting;
        this.fromThrowableToObject = fromThrowableToObject;
    }

    public static MediaType parse(String mediaTypeString) {
        if (mediaTypeString == null || mediaTypeString.isEmpty()) {
            return null;
        }
        return Arrays.stream(MediaType.values())
                .filter(m -> m.text.equals(mediaTypeString))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No such media type: " + mediaTypeString));
    }

    public Object toObject(String data, Class<?> clazz) {
        return toObjectFunction.apply(Pair.of(data, clazz));
    }

    public String fromObjectToSting(Object data) {
        return fromObjectToSting.apply(data);
    }

    public String getText() {
        return text;
    }

    public Object makeFromThrowable(Throwable throwable) {
        return fromThrowableToObject.apply(throwable);
    }
}
