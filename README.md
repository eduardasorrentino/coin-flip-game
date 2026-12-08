# Coin Flip Game

A Java desktop game that simulates a coin toss, developed to demonstrate the practical application of GoF design patterns.

## Features

- Interactive graphical user interface.
- Random coin toss simulation.
- Heads or tails selection.
- Score tracking.
- Five attempts per game.
- Game restart functionality.
- Minimalist dark and gold design.

## Design Patterns

### Singleton — Creational Pattern

Implemented in `GameManager.java` to ensure a single instance responsible for managing the game state, score and attempts.

### Facade — Structural Pattern

Implemented in `GameFacade.java` to provide a simplified interface between the graphical user interface and the game logic.

## Technologies

- Java 17
- Java Swing
- IntelliJ IDEA
- Git and GitHub

## Project Structure

| Class | Responsibility |
|---|---|
| Main | Application entry point |
| Coin | Random coin toss |
| GameManager | Game state management |
| GameFacade | Simplified access to game operations |
| GameWindow | Graphical user interface |

## How to Run

1. Clone this repository.
2. Open the project in IntelliJ IDEA.
3. Configure JDK 17 or higher.
4. Mark the `src` directory as Sources Root, if necessary.
5. Run the `Main.java` class.

## Academic Purpose

This project was developed for the Design Patterns course, focusing on software architecture, separation of responsibilities and GoF design patterns.

## Author

Eduarda Sorrentino — Systems for Internet student.
