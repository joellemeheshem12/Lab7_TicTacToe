package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.entities.GameMessage;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import il.cshaifasweng.OCSFMediatorExample.entities.Move;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.AbstractServer;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.ConnectionToClient;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Server-side game manager.
 * It stores the two players, the board, the current turn and validates every move.
 */
public class SimpleServer extends AbstractServer {
    private final char[][] board = new char[3][3];
    private final Map<ConnectionToClient, Character> symbols = new HashMap<>();
    private ConnectionToClient playerX;
    private ConnectionToClient playerO;
    private char currentTurn = 'X';
    private boolean gameStarted = false;
    private final Random random = new Random();

    public SimpleServer(int port) {
        super(port);
    }

    @Override
    protected synchronized void handleMessageFromClient(Object msg, ConnectionToClient client) {
        if (!(msg instanceof GameMessage)) {
            return;
        }

        GameMessage message = (GameMessage) msg;
        String type = message.getType();

        try {
            if ("join".equals(type)) {
                handleJoin(client);
            } else if ("move".equals(type)) {
                handleMove((Move) message.getData(), client);
            } else if ("reset".equals(type)) {
                resetGame();
                broadcastState("New game started. " + currentTurn + " begins.");
            } else if ("leave".equals(type)) {
                removeClient(client);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleJoin(ConnectionToClient client) throws IOException {
        if (symbols.containsKey(client)) {
            sendStateTo(client, "You are already connected.");
            return;
        }

        if (symbols.size() >= 2) {
            client.sendToClient(new GameMessage("status", "Game already has two players. Please try again later."));
            return;
        }

        if (symbols.isEmpty()) {
            // First player waits until the second player connects.
            char firstSymbol = random.nextBoolean() ? 'X' : 'O';
            assignPlayer(client, firstSymbol);
            client.sendToClient(new GameMessage("assign", firstSymbol));
            sendStateTo(client, "Waiting for second player...");
        } else {
            // Second player gets the opposite symbol.
            char secondSymbol = playerX == null ? 'X' : 'O';
            assignPlayer(client, secondSymbol);
            client.sendToClient(new GameMessage("assign", secondSymbol));

            // Make sure the first player also knows its symbol.
            if (playerX != null) {
                playerX.sendToClient(new GameMessage("assign", 'X'));
            }
            if (playerO != null) {
                playerO.sendToClient(new GameMessage("assign", 'O'));
            }

            currentTurn = random.nextBoolean() ? 'X' : 'O';
            gameStarted = true;
            clearBoard();
            broadcastState("Both players connected. " + currentTurn + " starts.");
        }
    }

    private void assignPlayer(ConnectionToClient client, char symbol) {
        symbols.put(client, symbol);
        if (symbol == 'X') {
            playerX = client;
        } else {
            playerO = client;
        }
    }

    private void handleMove(Move move, ConnectionToClient client) throws IOException {
        if (!gameStarted) {
            client.sendToClient(new GameMessage("status", "Waiting for another player."));
            return;
        }

        Character playerSymbol = symbols.get(client);
        if (playerSymbol == null) {
            client.sendToClient(new GameMessage("status", "You are not one of the two active players."));
            return;
        }

        if (playerSymbol != currentTurn || move.getSymbol() != currentTurn) {
            client.sendToClient(new GameMessage("status", "It is not your turn."));
            return;
        }

        int row = move.getRow();
        int col = move.getCol();
        if (row < 0 || row > 2 || col < 0 || col > 2) {
            client.sendToClient(new GameMessage("status", "Invalid cell."));
            return;
        }

        if (board[row][col] != '\0') {
            client.sendToClient(new GameMessage("status", "Cell is already taken."));
            return;
        }

        board[row][col] = currentTurn;
        char winner = findWinner();

        if (winner != '\0') {
            gameStarted = false;
            broadcastGameState("Player " + winner + " won!", winner, false);
            return;
        }

        if (isBoardFull()) {
            gameStarted = false;
            broadcastGameState("Draw!", '\0', true);
            return;
        }

        currentTurn = currentTurn == 'X' ? 'O' : 'X';
        broadcastState("Turn: " + currentTurn);
    }

    private void resetGame() throws IOException {
        clearBoard();
        currentTurn = random.nextBoolean() ? 'X' : 'O';
        gameStarted = symbols.size() == 2;
    }

    private void clearBoard() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board[i][j] = '\0';
            }
        }
    }

    private void broadcastState(String text) throws IOException {
        broadcastGameState(text, '\0', false);
    }

    private void broadcastGameState(String text, char winner, boolean draw) throws IOException {
        GameState state = new GameState(board, currentTurn, winner, draw, gameStarted, text);
        GameMessage message = new GameMessage("state", state);
        if (playerX != null) {
            playerX.sendToClient(message);
        }
        if (playerO != null) {
            playerO.sendToClient(message);
        }
    }

    private void sendStateTo(ConnectionToClient client, String text) throws IOException {
        GameState state = new GameState(board, currentTurn, '\0', false, gameStarted, text);
        client.sendToClient(new GameMessage("state", state));
    }

    private char findWinner() {
        for (int i = 0; i < 3; i++) {
            if (board[i][0] != '\0' && board[i][0] == board[i][1] && board[i][1] == board[i][2]) {
                return board[i][0];
            }
            if (board[0][i] != '\0' && board[0][i] == board[1][i] && board[1][i] == board[2][i]) {
                return board[0][i];
            }
        }
        if (board[0][0] != '\0' && board[0][0] == board[1][1] && board[1][1] == board[2][2]) {
            return board[0][0];
        }
        if (board[0][2] != '\0' && board[0][2] == board[1][1] && board[1][1] == board[2][0]) {
            return board[0][2];
        }
        return '\0';
    }

    private boolean isBoardFull() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == '\0') {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    synchronized protected void clientDisconnected(ConnectionToClient client) {
        removeClient(client);
    }

    private synchronized void removeClient(ConnectionToClient client) {
        Character removed = symbols.remove(client);
        if (removed == null) {
            return;
        }
        if (removed == 'X') {
            playerX = null;
        } else {
            playerO = null;
        }
        gameStarted = false;
        clearBoard();
        try {
            ConnectionToClient remaining = playerX != null ? playerX : playerO;
            if (remaining != null) {
                sendStateTo(remaining, "The other player disconnected. Waiting for a new player...");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void serverStarted() {
        System.out.println("Server started on port " + getPort());
    }

    @Override
    protected void serverStopped() {
        System.out.println("Server stopped.");
    }
}
