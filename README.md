# CubeTimer App

A Kotlin console application for speedcubing enthusiasts to time solves, generate scrambles with visual ASCII scramble previews, and manage cuber profiles with JSON persistence.

## Features

- **Speedcubing Timer & Scramble Tools**
  - Interactive console solve timer.
  - Standard Rubik's Cube scramble generator.
  - Console-based draw scramble visualization to verify cube state before solving.
- **Leaderboards & Sorting**
  - Filter records dynamically by WCA/puzzle event (`2x2`, `3x3`, etc.).
  - View personal top 50 solves, global top 50 solves across all users, and top 50 event leaderboards (ranked by each user's personal best).
  - Sort any solve list by **Fastest**, **Slowest**, **Newest**, or **Oldest**.
- **User Profile Management & Security**
  - Create and view cuber profiles (search by ID, search by username, or list all users).
  - Passcode-protected account management to update username, passcode, country, and retirement status.
  - Passcode-verified deletion of individual solves or entire user accounts (with automatic cascading removal of all associated solves).
- **Daily Activity & Solve Reports**
  - Personal same-day solve report grouping solves chronologically (`dd/MM/yyyy`) with daily solve counts, best times, averages, and individual solve breakdowns.
  - System-wide users report summarizing daily activity per user and per WCA event, while also identifying registered users with zero recorded solves.
- **Data Persistence**
  - Serialization and deserialization of user profiles, events, and solve records to JSON files via Jackson.

## Tech Stack

- **Language:** Kotlin `2.4.10` (JVM Toolchain 25)
- **Build Tool:** Gradle (Kotlin DSL)
- **Serialization:** Jackson 3 (`jackson-databind`, `jackson-module-kotlin`, `jackson-dataformat-xml`)
- **Logging:** `kotlin-logging-jvm` & SLF4J Simple
- **Testing & Quality:** JUnit 5, JaCoCo (code coverage), Ktlint (`1.8.0`), Dokka (KDoc site generation)

## Prerequisites

- **JDK 25** (or compatible JDK configured for Gradle toolchain)
- **Git**

## Getting Started

### 1. Clone the repository
```bash
git clone [https://github.com/MatthewHoran27/cubeTimer-app.git](https://github.com/MatthewHoran27/cubeTimer-app.git)
cd cubeTimer-app
