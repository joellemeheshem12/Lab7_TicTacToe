# Lab 7 – OCSF + EventBus: Multiplayer Tic-Tac-Toe

A two-player Tic-Tac-Toe game built on the OCSF client-server framework, using
GreenRobot **EventBus** to deliver server messages to the JavaFX UI.

## Modules

- **entities** – shared serializable messages (`GameMessage`, `Move`, `GameState`).
- **server** – `SimpleServer` (extends OCSF `AbstractServer`) coordinates the game:
  assigns X/O randomly, picks who starts, validates every move, detects win/draw,
  and broadcasts the board to both players.
- **client** – JavaFX app. `SimpleClient` (extends OCSF `AbstractClient`) receives
  server messages and posts them on EventBus; `PrimaryController` subscribes and
  updates the board.

## Build

Requires **JDK 17+** and Maven.

```bash
mvn clean package
```

This produces the runnable jars:

- `server/target/server-0.0.1-SNAPSHOT-jar-with-dependencies.jar`
- `client/target/client-0.0.1-SNAPSHOT.jar`

## Run

### Same computer (two players)

1. Start the server:
   ```bash
   java -jar server/target/server-0.0.1-SNAPSHOT-jar-with-dependencies.jar
   ```
2. Start a client, enter `localhost` in the connection dialog:
   ```bash
   java -jar client/target/client-0.0.1-SNAPSHOT.jar
   ```
3. Start a second client (same command) and enter `localhost` again.

### Two different computers

1. **Host computer** runs the server. Find its LAN IPv4 address (`ipconfig`) and
   allow TCP port 3000 through the firewall.
2. Each player runs the client jar and enters the **host computer's IP** in the
   connection dialog.

> Server and client must use the same port (default **3000**), and both machines
> must be on the same network.

## Game flow

- The first player to connect waits until a second player joins.
- The server randomly assigns X/O and randomly chooses who starts.
- Players click cells in the JavaFX board; the server validates the turn and the
  cell, then broadcasts the updated state to both clients.
- Win and draw are detected by the server. **New Game** resets the board.
