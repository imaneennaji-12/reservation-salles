package server;
import java.net.ServerSocket;
import java.net.Socket;

public class ReservationServer {
    public static final int PORT = 5000;

    public static void main(String[] args) {
        try (ServerSocket serveur = new ServerSocket(PORT)) {
            System.out.println("Serveur démarré sur le port " + PORT);
            while (true) {
                Socket client = serveur.accept();               // attend un client
                System.out.println("Client connecté : " + client.getInetAddress());
                new Thread(new ClientHandler(client)).start();  // un thread par client
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}