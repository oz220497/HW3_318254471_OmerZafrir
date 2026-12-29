package exe3KnockKnock;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;

public class KnockKnockClient {
    private static final String END_TURN = "<<END_TURN>>";

    public static void main(String[] args) throws IOException {
        int port = 4444;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port, defaulting to 4444.");
            }
        }

        Socket kkSocket = null;
        PrintWriter out = null;
        BufferedReader in = null;

        try {
            kkSocket = new Socket("127.0.0.1", port);
            out = new PrintWriter(kkSocket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(kkSocket.getInputStream()));
        } catch (UnknownHostException e) {
            System.err.println("Don't know about host: 127.0.0.1");
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Couldn't get I/O for the connection to port " + port);
            System.exit(1);
        }

        try (BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in))) {
            if (port == KnockKnockServer.REGISTRATION_PORT) {
                runRegistrationClient(in, out, stdIn);
            } else {
                runKnockKnockClient(in, out, stdIn);
            }
        } finally {
            out.close();
            in.close();
            kkSocket.close();
        }
    }

    private static void runKnockKnockClient(BufferedReader in, PrintWriter out, BufferedReader stdIn) throws IOException {
        String fromServer;
        while ((fromServer = in.readLine()) != null) {
            System.out.println("Server: " + fromServer);
            if (fromServer.equals("Bye.")) break;

            String fromUser = stdIn.readLine();
            if (fromUser != null) {
                System.out.println("Client: " + fromUser);
                out.println(fromUser);
            }
        }
    }

    private static void runRegistrationClient(BufferedReader in, PrintWriter out, BufferedReader stdIn) throws IOException {
        String line;
        boolean finished = false;

        while (!finished && (line = in.readLine()) != null) {
            if (END_TURN.equals(line)) {
                String fromUser = stdIn.readLine();
                if (fromUser == null) break;
                System.out.println("Client: " + fromUser);
                out.println(fromUser);
                continue;
            }

            System.out.println("Server: " + line);
            if (line.equals("Registration complete.")
                    || line.equals("Goodbye.")
                    || line.equals("Thanks. Your information has been updated.")
                    || line.equals("Invalid username or password.")) {
                finished = true;
            }
        }
    }
}