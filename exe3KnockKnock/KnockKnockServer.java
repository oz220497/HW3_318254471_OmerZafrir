package exe3KnockKnock;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class KnockKnockServer {
    public static final int KNOCK_KNOCK_PORT = 4444;
    public static final int REGISTRATION_PORT = 4445;

    public static void main(String[] args) {
        ClientRegistry registry = new ClientRegistry("backups");

        Thread kkAcceptor = new Thread(
            () -> acceptLoop(KNOCK_KNOCK_PORT, ClientHandler.ProtocolType.KNOCK_KNOCK, registry),
            "KK-Acceptor"
        );
        Thread regAcceptor = new Thread(
            () -> acceptLoop(REGISTRATION_PORT, ClientHandler.ProtocolType.RUPPIN_REGISTRATION, registry),
            "Reg-Acceptor"
        );

        kkAcceptor.start();
        regAcceptor.start();
    }

    private static void acceptLoop(int port, ClientHandler.ProtocolType type, ClientRegistry registry) {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server listening on port " + port + " (" + type + ")...");
            while (true) {
                Socket clientSocket = serverSocket.accept();
                Thread clientThread = new Thread(new ClientHandler(clientSocket, type, registry));
                clientThread.setDaemon(false);
                clientThread.start();
            }
        } catch (IOException e) {
            System.err.println("Could not listen on port " + port + ": " + e.getMessage());
        }
    }
}