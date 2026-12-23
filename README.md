# 3D Maze

A 3D maze game in Java and JavaFX, with first-person and third-person views, multi-floor mazes, a map
editor and two-player matches over the network.

Built by a team of two for an object-oriented programming course at National Yang Ming Chiao Tung
University, Taiwan, in spring 2022. It placed second among the course projects.

| First person | Third person |
|---|---|
| ![First-person view at the start of a maze](docs/images/normal-start.jpg) | ![Third-person view of the player model](docs/images/third-person.jpg) |
| **Item box in a two-player match** | **Hint map in a multi-floor maze** |
| ![An item box and the health bar](docs/images/item-box.jpg) | ![Hint map of the explored floor](docs/images/multi-floor-hint-map.jpg) |

> **The code here is a development version from 13 June 2022, not the finished game.** The screenshots
> and the report show the finished version, which has not been recovered so far. See
> [what is missing](#source-code).

## Features

These describe the finished game.

- **Normal mode:** find the way out of a single-floor maze within the time limit.
- **3DMaze mode:** a maze over several floors, with a hint map of the parts already explored.
- **Multi-Player mode:** race an opponent on another computer to the goal, using four kinds of items
  and shooting to slow them down.
- **Map editor:** draw a maze with the mouse, then play it. Maps with no solution are rejected.

## How it works

- **Networking:** a server and two clients communicate over TCP sockets, with separate threads for
  reading and writing. The server decides hits, item pickups and the winner. Each message from the
  server starts with a code that tells the client how to read the rest.
- **3D collision detection:** for each wall, the game remembers which axis the player entered last,
  and uses it to push the player back to the correct face.
- **Map checking:** a depth-first search confirms that a custom map has a route from start to goal.

The report covers these in more detail, along with the problems we met and what we left unsolved.

## Source code

The code in [`src`](src) is the newest version found so far. Compared with the finished game:

- Normal mode, 3DMaze mode and the map editor are there, but reaching the goal does not end the game,
  and the timer only counts down.
- Two players can connect and see each other move, but both must run on the same computer, because the
  address is fixed to `localhost`.
- An item box is shown but cannot be picked up. Health, shooting and the player model are not there yet.

The code is unchanged. The six texture images are replacements, because the source of the originals is
unknown, so the walls look different from the screenshots.

### Running it

You need a JDK and the [JavaFX SDK](https://openjfx.io). It was tested with Java 21 and JavaFX 21.0.5 on
macOS. Set `PATH_TO_FX` to the `lib` folder of the JavaFX SDK, then:

```sh
javac -encoding UTF-8 --module-path "$PATH_TO_FX" --add-modules javafx.controls,javafx.fxml -d out src/*.java
cp src/*.fxml src/*.jpg out/
java --module-path "$PATH_TO_FX" --add-modules javafx.controls,javafx.fxml -cp out Main
```

For two players, start the game twice, choose **Multi-Players** in both, then press **Host** in one and
**Client** in the other.

## Controls

Items and shooting are only in the finished game.

| Input | Action |
|---|---|
| <kbd>W</kbd> <kbd>A</kbd> <kbd>S</kbd> <kbd>D</kbd> | Move |
| Mouse | Look around |
| <kbd>P</kbd> | Switch between first and third person |
| <kbd>Space</kbd> / <kbd>Shift</kbd> | Move up / down (3DMaze mode) |
| <kbd>H</kbd> | Show the hint map (3DMaze mode) |
| <kbd>C</kbd> | Use an item (Multi-Player mode) |
| Left mouse button | Shoot (Multi-Player mode) |

## Report

- [Final report in English](docs/final-report-en.md), with class diagram, flowchart and all screenshots
- [Original report in Chinese (PDF)](docs/final-report-zh.pdf)

## Credits

The game and the report are our own work from 2022. [Claude](https://claude.com/claude-code) helped put this
repository together: the README, the English translation of the report and the replacement textures.
