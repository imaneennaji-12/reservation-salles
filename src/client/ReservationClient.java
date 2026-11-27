package client;

import model.Request;
import model.Response;
import java.io.*;
import java.net.Socket;

public class ReservationClient {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public void connecter(String host, int port) throws IOException {
        socket = new Socket(host, port);
        out = new ObjectOutputStream(socket.getOutputStream());  // out d'abord
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());
    }

    public synchronized Response envoyer(Request req) throws IOException, ClassNotFoundException {
        out.reset();
        out.writeObject(req);
        out.flush();
        return (Response) in.readObject();
    }

    public void fermer() {
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
    }
}