package lab34;

public class NotEnoughSpaceException extends IllegalArgumentException {
    public NotEnoughSpaceException(String message) {
        super(message);
    }
}