package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.entities.GameMessage;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;

import java.io.IOException;

/** JavaFX client entry point. */
public class App extends Application {
    private static Scene scene;
    private SimpleClient client;

    @Override
    public void start(Stage stage) throws IOException {
        client = SimpleClient.getClient();

        // GUI to initialize the connection (server IP/host).
        TextInputDialog dialog = new TextInputDialog(SimpleClient.DEFAULT_HOST);
        dialog.setTitle("Connect to Server");
        dialog.setHeaderText("Enter the server IP address");
        dialog.setContentText("Host:");
        String host = dialog.showAndWait().orElse(SimpleClient.DEFAULT_HOST);
        client.setHost(host.isBlank() ? SimpleClient.DEFAULT_HOST : host.trim());

        client.openConnection();

        scene = new Scene(loadFXML("primary"), 640, 520);
        stage.setTitle("Tic-Tac-Toe Client");
        stage.setScene(scene);
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    @Override
    public void stop() throws Exception {
        if (client != null && client.isConnected()) {
            client.sendToServer(new GameMessage("leave", null));
            client.closeConnection();
        }
        super.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
