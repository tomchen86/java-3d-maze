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

> **The source code is not in this repository yet.** The finished version shown here has not been
> recovered so far; only an earlier development version has been found. For now this repository holds
> the project report.

## Features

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

## Controls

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
