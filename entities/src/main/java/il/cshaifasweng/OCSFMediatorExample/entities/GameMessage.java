package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

/**
 * Generic message that is sent between the Tic-Tac-Toe client and server.
 * type defines the action, data contains the relevant object.
 */
public class GameMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    private String type;
    private Object data;

    public GameMessage(String type, Object data) {
        this.type = type;
        this.data = data;
    }

    public String getType() {
        return type;
    }

    public Object getData() {
        return data;
    }
}
