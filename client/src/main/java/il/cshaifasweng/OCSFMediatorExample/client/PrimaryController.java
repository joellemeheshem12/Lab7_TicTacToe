package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.entities.GameMessage;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import il.cshaifasweng.OCSFMediatorExample.entities.Move;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.io.IOException;

/** JavaFX controller for the Tic-Tac-Toe board. */
public class PrimaryController {
    @FXML
    private Label statusLabel;

    @FXML
    private Label symbolLabel;

    @FXML
    private GridPane boardGrid;

    @FXML
    private Button resetButton;

    private final Button[][] cells = new Button[3][3];
    private char mySymbol = '\0';
    private boolean gameStarted = false;
    private boolean gameOver = false;
    private char currentTurn = 'X';

    @FXML
    void initialize() {
        EventBus.getDefault().register(this);
        buildBoard();
        statusLabel.setText("Connecting to server...");
        symbolLabel.setText("Symbol: not assigned yet");
        try {
            SimpleClient.getClient().sendToServer(new GameMessage("join", null));
        } catch (IOException e) {
            statusLabel.setText("Could not join game: " + e.getMessage());
        }
    }

    private void buildBoard() {
        boardGrid.getChildren().clear();
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                Button button = new Button("");
                button.setPrefSize(110, 110);
                button.setStyle("-fx-font-size: 34px; -fx-font-weight: bold;");
                final int r = row;
                final int c = col;
                button.setOnAction(event -> sendMove(r, c));
                cells[row][col] = button;
                boardGrid.add(button, col, row);
            }
        }
    }

    private void sendMove(int row, int col) {
        if (!gameStarted || gameOver) {
            statusLabel.setText("Game is not active yet.");
            return;
        }
        if (mySymbol == '\0') {
            statusLabel.setText("You do not have a symbol yet.");
            return;
        }
        if (mySymbol != currentTurn) {
            statusLabel.setText("It is not your turn.");
            return;
        }
        try {
            SimpleClient.getClient().sendToServer(new GameMessage("move", new Move(row, col, mySymbol)));
        } catch (IOException e) {
            statusLabel.setText("Could not send move: " + e.getMessage());
        }
    }

    @FXML
    private void resetGame() {
        try {
            SimpleClient.getClient().sendToServer(new GameMessage("reset", null));
        } catch (IOException e) {
            statusLabel.setText("Could not reset game: " + e.getMessage());
        }
    }

    @Subscribe
    public void onServerMessage(ServerMessageEvent event) {
        Platform.runLater(() -> handleServerMessage(event.getMessage()));
    }

    private void handleServerMessage(GameMessage message) {
        if ("assign".equals(message.getType())) {
            mySymbol = (Character) message.getData();
            symbolLabel.setText("Your symbol: " + mySymbol);
        } else if ("state".equals(message.getType())) {
            updateGameState((GameState) message.getData());
        } else if ("status".equals(message.getType())) {
            statusLabel.setText(String.valueOf(message.getData()));
        }
    }

    private void updateGameState(GameState state) {
        char[][] board = state.getBoard();
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                char value = board[row][col];
                cells[row][col].setText(value == '\0' ? "" : String.valueOf(value));
            }
        }

        currentTurn = state.getCurrentTurn();
        gameStarted = state.isGameStarted();
        gameOver = state.getWinner() != '\0' || state.isDraw();

        String text = state.getMessage();
        if (gameStarted && !gameOver) {
            text += " | " + (currentTurn == mySymbol ? "Your turn" : "Opponent turn");
        }
        statusLabel.setText(text);
    }
}
