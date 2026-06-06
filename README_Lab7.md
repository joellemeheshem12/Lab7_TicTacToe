# Lab 7 – OCSF + EventBus Tic-Tac-Toe Solution

## What to replace/add

Copy these files into your existing project:

### entities module
- `entities/src/main/java/il/cshaifasweng/OCSFMediatorExample/entities/GameMessage.java`
- `entities/src/main/java/il/cshaifasweng/OCSFMediatorExample/entities/Move.java`
- `entities/src/main/java/il/cshaifasweng/OCSFMediatorExample/entities/GameState.java`

### server module
Replace:
- `server/src/main/java/il/cshaifasweng/OCSFMediatorExample/server/App.java`
- `server/src/main/java/il/cshaifasweng/OCSFMediatorExample/server/SimpleServer.java`

### client module
Replace/add:
- `client/src/main/java/il/cshaifasweng/OCSFMediatorExample/client/App.java`
- `client/src/main/java/il/cshaifasweng/OCSFMediatorExample/client/Main.java`
- `client/src/main/java/il/cshaifasweng/OCSFMediatorExample/client/SimpleClient.java`
- `client/src/main/java/il/cshaifasweng/OCSFMediatorExample/client/PrimaryController.java`
- `client/src/main/java/il/cshaifasweng/OCSFMediatorExample/client/ServerMessageEvent.java`
- `client/src/main/resources/il/cshaifasweng/OCSFMediatorExample/client/primary.fxml`

## How to run in IntelliJ

1. Open the parent project.
2. Run Maven install on the parent project:
   ```bash
   mvnd clean install
   ```
3. Run the server module:
   ```bash
   cd server
   mvnd clean install exec:java
   ```
4. Run the client module:
   ```bash
   cd client
   mvnd javafx:run
   ```
5. Enable `Allow multiple instances` in the client run configuration.
6. Run a second client.

## Game behavior

- The first connected player waits.
- When the second player connects, the server randomly assigns X/O.
- The server randomly chooses who starts.
- Clients click cells in the JavaFX GUI.
- The server validates turns and occupied cells.
- The server broadcasts the updated board to both clients through OCSF.
- The client receives the message and uses EventBus to update the controller.
