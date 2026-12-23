# Project Final Report – 3D Maze

> English translation of the [original report in Chinese](final-report-zh.pdf), submitted in June 2022.
> The screenshots and diagrams come from the original.

**Contents:** [Team members](#a-team-members) ·
[Project description](#b-project-description) ·
[Class hierarchy](#c-class-hierarchy) ·
[Flowchart](#d-flowchart) ·
[Algorithms and techniques](#e-algorithms-and-techniques) ·
[Project result](#f-project-result) ·
[Questions and discussion](#g-questions-and-discussion) ·
[References](#h-references) ·
[Reflections](#i-reflections)

## a. Team members

- 謝承恩
- 陳漢棠 (Tom Chen)

## b. Project description

We started from the idea of simulating a real, physical maze, and designed three ways to play:

- **Normal mode** works like an ordinary walk-through maze in the real world.
- **3DMaze mode** is a more complex maze that branches in all three dimensions. Put simply, it is a
  maze with several floors, and solving it means moving back and forth between them.
- **Multi-Player mode** is a match over the network against a player on another computer. The two
  players race to find the exit. There is more to it than finding the way out: players come across
  item boxes that give hints or hinder the opponent, and on meeting the opponent they can click the
  mouse to shoot them and send them back to their spawn point.

## c. Class hierarchy

![Class diagram](images/class-diagram.png)

## d. Flowchart

Some labels were already cut off in the original. In full, they read:

- "Create Map"
- "if you are client in multi-player mode your map change to host's map"
- "choose single player or not"
- "you should launch server before you press the host button"
- "reach destination"

<img src="images/flowchart.png" alt="Flowchart from the menu, through mode, map and player selection, to reaching the goal" width="560">

## e. Algorithms and techniques

### 1. Checking that a custom map can be solved

We use a simple depth-first search (DFS). The map is converted to a two-dimensional array (0 is a
path, 1 is a wall), the start and goal are set, and a stack holds the positions to visit next.

### 2. Laying out the game screen

- `playScene`
  - `playRoot`
    - (some **2D** decorations)
    - `sub3D` (a `SubScene`)
      - `root3D`
        - (the **3D** objects, including the lights, walls and player model)

This structure lets the 2D decorations and the 3D maze appear together on one screen.

### 3. From map data to the screen

We treat the whole map as a grid, as the map editor shows. A simple `int` array is enough to
describe a map, and we wrote functions that take this array as input and build the maze in the game.

To add a new map, we only need to write the matching `int` array, or simply draw the map in the
editor's GUI and play it in the game.

The storage depends on the mode: Normal and Multi-Player maps are two-dimensional `int` arrays, and
3DMaze maps are three-dimensional `int` arrays.

### 4. Collision detection

Collision detection is harder in three dimensions. To keep the player from passing through any of a
wall's six faces, an array records, for each wall, the boundary the player crossed last. A wall
covers a range on each of the three axes, and a player inside that range counts as having crossed
the boundary on that axis.

Once we know which boundary was entered last, we can tell which side of the wall's centre the player
is on (negative for left, positive for right). Before the next screen update, the player's
coordinates are moved back to the boundary, which completes the collision check.

### 5. Hit detection for shooting

This part is not complete. Our shots have no physical bullet, so the check is fairly simple. We
compare the player's coordinates with the opponent's and use the width and height of the opponent's
body to work out the range of 3D angles that would hit. A player facing within that range hits the
opponent. We ran out of time to solve the problem of shots passing through walls.

### 6. Locking the cursor

A built-in Java listener keeps moving the cursor back to a fixed position. To turn the view with the
mouse, we measure how far the cursor moved on the screen before each reset and convert that distance
into the player's rotation.

### 7. Updating the game

A `Timeline` updates the game at regular intervals. Each time it runs, it first updates the game
state, such as the player's position and view angle, then updates the screen, and repeats.

### 8. Multiplayer

Multiplayer consists of one private server and two clients. The server is started first and waits
for both clients to join. It then runs two threads for each client, one reading from it and one
writing to it. Each client also runs two threads, one reading from the server and one writing to it.

The server decides whether a shot hits, who gets an item and who wins. The data exchanged includes
the map and item positions at the start, and then each player's coordinates, direction, whether they
are shooting, and so on.

### 9. Loading models

Because of limited time we used a third-party JAR. The idea is much the same as doing it by hand:
read the model's coordinates from the OBJ file and draw it with JavaFX's mesh classes. Once the model
is added to a `Group`, it can be scaled, moved and rotated.

## f. Project result

### 1. Game menu

<img src="images/menu.png" alt="Game menu" width="480">

- **PlayMode**: choose Normal or 3DMaze mode.
- **Map**: choose the map to play.
- **Create My Own Map**: draw a map for Normal mode. The finished map is added to the Map list
  automatically.
- **Multi-Players**: open the connection screen. The match starts once both players are connected.
- **Start**: start Normal or 3DMaze mode, depending on PlayMode.

### 2. Connection screen

<img src="images/multiplayer-lobby.png" alt="Connection screen with Host and Client buttons and a field for the IP address" width="480">

A player can be the host or the client. The map is the one the host selected before opening this
screen. The client types the IP address of the host to connect to.

The match starts as soon as the host and client are paired.

### 3. Map editor

<img src="images/map-editor.png" alt="Map editor grid with walls, start and goal" width="480">

Click and drag to draw walls (black) or erase them (back to blue). The start (red) and the goal
(green) can also be dragged to new positions.

If there is no route from the start to the goal, the map is not created.

### 4. Playing Normal mode

<img src="images/normal-start.jpg" alt="Normal mode, red light at the start" width="480">

*The start of the game. Red light marks the spawn point.*

Move with <kbd>W</kbd> <kbd>A</kbd> <kbd>S</kbd> <kbd>D</kbd>, look around with the mouse, and try to
reach the goal within the time limit.

<img src="images/normal-win.jpg" alt="You Win message at the goal, lit in green" width="480">

*Green light marks the goal. Reaching it shows "You Win!".*

<img src="images/third-person.jpg" alt="Third-person view of the player model" width="480">

*Press <kbd>P</kbd> to switch between first-person and third-person views.*

### 5. Playing 3DMaze mode

<img src="images/multi-floor-start.jpg" alt="3DMaze mode at the start" width="480">

*The start of the game. Red light marks the spawn point here too.*

<kbd>W</kbd> <kbd>A</kbd> <kbd>S</kbd> <kbd>D</kbd> move the player as before. In this mode
<kbd>Space</kbd> and <kbd>Shift</kbd> also move up and down along the y axis.

<img src="images/multi-floor-hint-map.jpg" alt="Hint map showing the explored part of a floor" width="480">

*Press <kbd>H</kbd> to show a hint map of the parts of each floor explored so far.*

<img src="images/multi-floor-goal.jpg" alt="Goal of the 3DMaze mode, lit in green" width="480">

*Green light marks the goal here too.*

### 6. Playing Multi-Player mode

<img src="images/item-box.jpg" alt="An item box in the maze" width="480">

*Item boxes are scattered around the maze. Collected items appear in the squares at the top right.*

There are four items. Press <kbd>C</kbd> to use one.

| | Item | Effect |
|---|---|---|
| <img src="images/item-1.jpg" alt="First-aid kit icon" width="64"> | Health pack | Restores health |
| <img src="images/item-2.jpg" alt="Teleport icon" width="64"> | Teleport | Moves you to the opponent's position |
| <img src="images/item-3.jpg" alt="Magnifying glass with a minus sign" width="64"> | Reduced vision | Shrinks the opponent's field of view |
| <img src="images/item-4.jpg" alt="Map icon" width="64"> | Minimap | Shows a hint map |

<img src="images/minimap.jpg" alt="Minimap in the top left corner" width="480">

*The minimap item shows a small map at the top left. Green is the goal, blue is you and yellow is the
opponent.*

<img src="images/reduced-vision.jpg" alt="Darkened view caused by the reduced vision item" width="480">

*What the opponent sees after you use the reduced vision item. The effect lasts 10 seconds.*

<img src="images/attack-left.jpg" alt="The attacking player's view" width="400"> <img src="images/attack-right.jpg" alt="The attacked player's view, with less health" width="400">

*On meeting the opponent, aim the crosshair at them and hold the left mouse button to lower their
health. Here the player on the left is attacking the player on the right, whose health has dropped.
At zero health, a player returns to their spawn point.*

<img src="images/win-lose.jpg" alt="You Win on one screen and You Lose on the other" width="800">

*When one player reaches the goal, they see "You Win!" and the opponent sees "You Lose".*

## g. Questions and discussion

### Combining 2D and 3D on one screen

At first we misunderstood `SubScene`. We thought the areas shown by different `SubScene`s could not
overlap in a window, and were stuck on this for a while. Then we found a **scene graph structure** on
Stack Overflow that combines 2D and 3D, and things became clearer.

We still ran into many problems, and later found that they all came from **`PointLight`**. After we
moved the light from `playRoot` to `root3D`, one level deeper, **it no longer appeared at its own
coordinates**. The light that should have followed the player was not near the player at all, so
nothing could be seen.

We later found a constant ratio between the two: in the X and Y directions the light appeared at
1/1.5 of its actual coordinates, while the Z direction was normal. Multiplying the light's X and Y
coordinates by 1.5 did put it in the right place. But we only came across 1.5 by testing. We do not
know where it comes from, and on my teammate's computer it was not needed at all.

### Passing data in multiplayer

Communication between the players is quite complex. For example, when one player picks up an item, the
item box has to disappear for both players, but only one of them receives the item. Designing a
correct way to pass these messages took us a long time.

Every value sent must be matched by exactly one read. Otherwise the program blocks on that line
forever. The server sends data in many different situations. Having the server decide what to do with
the data it received was not hard. The biggest problem was how the client could read each message
correctly.

Our solution was a **`switch`**. The first `int` of every message from the server identifies the
situation, and the client reads and responds according to that value. On the server side there was
only one set of variables, but two `WriteToClient` threads running at the same time. **The variables
the server uses to identify the situation therefore had to be stored as a set, one for each client**
(for example `int command[2]`), so that each thread reads its own. Otherwise there would be
**synchronization** problems.

### Switching the cursor

The cursor has to disappear when the main game screen opens. For a reason we do not know, setting it
to `NONE` and then back to `DEFAULT` on returning to the main menu left the cursor invisible in the
menu as well. After many tests we stumbled on something that works: on returning to the menu, set the
cursor to `null` first and then to `DISAPPEAR`. This does not properly solve the problem, and we
could not find the cause.

### Running the program

Loading the models uses a third-party JAR, so `-cp *.jar` has to be added when compiling. When we ran
the program, however, it kept reporting `Main not found`, and we never solved this. It does run
normally from VS Code, NetBeans and similar tools.

## h. References

- Java documentation
- JavaFX documentation
- Stack Overflow

## i. Reflections

### 謝承恩

Compared with my courses in the past two semesters, I put far more effort into this semester's
project. The game turned out much better than we expected at the start of the semester. We only meant
to design a complete maze built from 3D objects, and never thought we would end up with a more complex
maze mode and an online mode with items. Time was too tight at the end, so a lot of the visual design
was left out, which may be why we just missed first place. Still, being selected among the winning
teams for the first time made me very happy.

To get the results we wanted, we relied heavily on the Java and JavaFX documentation and looked up
many answers on Stack Overflow. I learned a lot beyond the lecture notes, including drawing 3D
objects, using `SubScene` and setting up lighting. The project also made me more familiar with the
tools taught in class. The most useful were Java's property binding, network communication, and
planning and changing the scene graph. If I had to name the one ability I gained most from this maze
game, it would be learning how functions work from their documentation, which will help me teach
myself new functions and languages in the future.

Finally, I want to thank my teammate 陳漢棠. We did not know each other before we teamed up, but 陳漢棠
was a great teammate to work with. Before every demo I would hear about yet another night without
sleep. Thank you for helping to complete many key parts of the game.

### 陳漢棠 (Tom Chen)

This was my first object-oriented programming course. Before it I had only taken Fortran in my first
year and JavaScript in a general education course, so I am quite happy with this result, although I
know I could have done better. For example, I should not have rushed the presentation, and the demo
should have helped the audience understand the details we had worked hard on. But the process matters
most. I felt great joy when an idea in my mind became real through my own effort, and perhaps that is
why I like programming so much.

Because I did not have much background, I had thought that just passing the project would be enough.
But my teammate's drive and hard work took us into the winning group, and even to second place, and
gave me the memory of finishing a project together. It is also thanks to my teammate that we ended
up with a piece of work that gives such a sense of achievement.
