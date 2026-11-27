package model;
import java.io.Serializable;

public class Response implements Serializable {
    private static final long serialVersionUID = 1L;
    private boolean succes;
    private String message;
    private Serializable data;

    public Response(boolean succes, String message, Serializable data) {
        this.succes = succes; this.message = message; this.data = data;
    }
    public static Response ok(String message, Serializable data) { return new Response(true, message, data); }
    public static Response ko(String message) { return new Response(false, message, null); }

    public boolean isSucces() { return succes; }
    public String getMessage() { return message; }
    public Serializable getData() { return data; }
}