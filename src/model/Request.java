package model;
import java.io.Serializable;

public class Request implements Serializable {
    private static final long serialVersionUID = 1L;
    private String action;
    private Serializable data;

    public Request(String action, Serializable data) { this.action = action; this.data = data; }
    public String getAction() { return action; }
    public Serializable getData() { return data; }
}