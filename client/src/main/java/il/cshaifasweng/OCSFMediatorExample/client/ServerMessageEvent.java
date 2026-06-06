package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.entities.GameMessage;

/** EventBus wrapper for messages received from the server. */
public class ServerMessageEvent {
    private final GameMessage message;

    public ServerMessageEvent(GameMessage message) {
        this.message = message;
    }

    public GameMessage getMessage() {
        return message;
    }
}
