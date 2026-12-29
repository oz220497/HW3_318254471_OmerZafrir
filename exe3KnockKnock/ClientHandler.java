package exe3KnockKnock;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    public enum ProtocolType {
        KNOCK_KNOCK,
        RUPPIN_REGISTRATION
    }

    private final Socket clientSocket;
    private final ProtocolType protocolType;
    private final ClientRegistry registry;

    public ClientHandler(Socket clientSocket, ProtocolType protocolType, ClientRegistry registry) {
        this.clientSocket = clientSocket;
        this.protocolType = protocolType;
        this.registry = registry;
    }

    @Override
    public void run() {
        String clientInfo = clientSocket.getRemoteSocketAddress().toString();
        System.out.println("[" + protocolType + "] Client connected: " + clientInfo);

        try (
            Socket socket = this.clientSocket;
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            if (protocolType == ProtocolType.KNOCK_KNOCK) {
                KnockKnockProtocol kkp = new KnockKnockProtocol();
                String outputLine = kkp.processInput(null);
                out.println(outputLine);

                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    if (inputLine.equals("q")) break;
                    outputLine = kkp.processInput(inputLine);
                    out.println(outputLine);
                    if ("Bye.".equals(outputLine)) break;
                }
            } else {
                RuppinRegistrationProtocol regProtocol = new RuppinRegistrationProtocol(registry);
                regProtocol.handleSession(in, out);
            }
        } catch (IOException e) {
            System.err.println("[" + protocolType + "] Connection error (" + clientInfo + "): " + e.getMessage());
        } finally {
            System.out.println("[" + protocolType + "] Client disconnected: " + clientInfo);
        }
    }
}