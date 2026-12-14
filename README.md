# Wizard-Adventures

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Maven](https://img.shields.io/badge/Build-Apache%20Maven-C71A36?logo=apachemaven)
![JUnit 5](https://img.shields.io/badge/Tests-JUnit%205.11.4-25A162?logo=junit5)

A terminal-based text adventure and resource-simulation game set inside a wizard's alchemical manor. Built in Java 21 with Apache Maven, the game combines room-by-room exploration, item and NPC interactions, and a tick-based machine simulation pipeline.

---

## Features

- **Manor Exploration:** Navigate interconnected rooms, inspect environments and items, and unlock restricted exits.
- **Inventory & NPC Interaction:** Collect and activate items, converse with NPCs for clues and dialogue, and track your score.
- **Resource & Machine Simulation:** Operate alchemical machines (`Producer -> Converter -> Consumer`) across discrete simulation ticks and monitor live resource counts.
- **Admin Mode:** Launch with elevated debugging commands to spawn resources and bypass locked exits during testing.
- **Automated Test Suite:** Includes JUnit 5 tests to validate core gameplay mechanics before extending the codebase.

---

## Prerequisites

- **Java Development Kit (JDK):** Version 21 or higher
- **Apache Maven:** Version 3.6+ (for compiling, running, and testing)

---

## Getting Started

### 1. Run the Game (Standard Mode)

Compile the project and launch `org.uob.a2.Main` via Maven:

```bash
mvn clean compile && mvn exec:java
```

> **Note:** Game progress is not saved when exiting the session.

### 2. Run in Admin Mode

Pass the `admin` argument at startup to unlock administrative debugging commands:

```bash
mvn clean compile && mvn exec:java -Dexec.args=admin
```

- **Admin Password:** `password`

---

## Gameplay Commands

### Standard Commands

| Command | Description |
| :--- | :--- |
| `move <direction>` | Move to an adjacent room (`<direction>` is the name of the exit). |
| `look` | Display details about the room you are currently in. |
| `look <item>` | Display the description of a specific item in the room. |
| `take <item>` / `get <item>` | Pick up an item from the room and add it to your inventory. |
| `inventory` | List all items currently in your inventory. |
| `use <item>` / `activate <item>` | Use or activate an item. |
| `talk <npc>` / `talk to <npc>` | Speak with an NPC and view their dialogue. |
| `score` | Display your current score. |
| `name` | Display your character's current name. |
| `name <player name>` | Update your character's name. |
| `wait` | Advance **1 complete simulation tick** (`Producer -> Converter -> Consumer`). |
| `toggle <machine>` | Switch a machine `ON` or `OFF`. |
| `status` | Display current resource counts. |
| `help` | Show the in-game command list. |
| `quit` / `exit` | Exit the game (progress is not saved). |

### Admin Commands

Available only when running with `-Dexec.args=admin` and authenticated with the admin password:

| Command | Description |
| :--- | :--- |
| `resource <name> <amt>` | Add a specified amount of a resource directly to your pool. |
| `unlock <exit>` | Unlock any exit immediately without requiring a key. |

---

## Simulation Pipeline

Each `wait` command executes one full production cycle in strict order:

1. **Producer:** Active producer machines generate base resources.
2. **Converter:** Active converter machines refine available inputs into secondary resources.
3. **Consumer:** Active consumer machines utilize resources to drive manor processes or scoring.

Use `toggle <machine>` to manage active machines and `status` to inspect current resource levels between ticks.

---

## Testing & Extending

Run the JUnit 5 test suite to verify that the core game logic passes all checks before adding new rooms, machines, or commands:

```bash
mvn clean test
```
