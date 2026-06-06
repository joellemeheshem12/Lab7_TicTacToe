package il.cshaifasweng.OCSFMediatorExample.server;

import java.io.IOException;

/** Server entry point. Run this before running the clients. */
public class App {
    private static SimpleServer server;

    public static void main(String[] args) throws IOException {
        int port = 3000;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {
                System.out.println("Invalid port argument. Using default port 3000.");
            }
        }

        server = new SimpleServer(port);
        System.out.println("Tic-Tac-Toe server is listening on port " + port);
        server.listen();
    }
}
