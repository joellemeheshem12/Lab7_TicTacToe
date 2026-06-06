package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.client.ocsf.AbstractClient;
import il.cshaifasweng.OCSFMediatorExample.entities.GameMessage;
import org.greenrobot.eventbus.EventBus;

import java.io.IOException;

/**
 * OCSF client. It receives server messages and forwards them to JavaFX controllers through EventBus.
 */
public class SimpleClient extends AbstractClient {
    private static SimpleClient client = null;
    public static final int DEFAULT_PORT = 3000;
    public static final String DEFAULT_HOST = "localhost";

    private SimpleClient(String host, int port) throws IOException {
        super(host, port);
    }

    public static SimpleClient getClient() {
        if (client == null) {
            try {
                client = new SimpleClient(DEFAULT_HOST, DEFAULT_PORT);
            } catch (IOException e) {
                throw new RuntimeException("Could not create client", e);
            }
        }
        return client;
    }

    @Override
    protected void handleMessageFromServer(Object msg) {
        if (msg instanceof GameMessage) {
            EventBus.getDefault().post(new ServerMessageEvent((GameMessage) msg));
        }
    }

    @Override
    protected void connectionClosed() {
        EventBus.getDefault().post(new ServerMessageEvent(new GameMessage("status", "Connection closed.")));
    }

    @Override
    protected void connectionException(Exception exception) {
        EventBus.getDefault().post(new ServerMessageEvent(new GameMessage("status", "Connection error: " + exception.getMessage())));
    }
}
