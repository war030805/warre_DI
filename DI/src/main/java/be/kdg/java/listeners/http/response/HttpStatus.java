package be.kdg.java.listeners.http.response;

public enum HttpStatus {
    OK(200),
    BAD_REQUEST(400),
    NOT_FOUND(404);

    private final int value;

    HttpStatus(int value) {
        this.value = value;
    }

    public static HttpStatus fromValue(int i) {
        HttpStatus closest = null;
        int smallestDiff = Integer.MAX_VALUE;
        for (HttpStatus httpStatus : values()) {
            int diff = Math.abs(httpStatus.value - i);

            if (diff == 0) {
                // exact match, klaar
                return httpStatus;
            }

            if (diff < smallestDiff) {
                smallestDiff = diff;
                closest = httpStatus;
            }
        }
        return closest;
    }

    public int getValue() {
        return value;
    }
}
