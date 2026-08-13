# BDO Boss Timer

BDO Boss Timer is a small Windows desktop widget created for personal use and as a JavaFX practice project.

The purpose of the application is to keep track of upcoming **Black Desert Online world bosses** even when the game is minimized. The timer runs independently from the game and can display desktop notifications before upcoming boss spawns.

> **THIS IS AN UNOFFICIAL FAN-MADE PROJECT.**
>
> **THIS PROJECT IS NOT AFFILIATED WITH PEARL ABYSS.**
>
> Black Desert Online, its name, trademarks, and related game assets belong to Pearl Abyss and their respective rights holders.
>
> This application was created primarily for **personal use and educational purposes**.


## Development Environment

The application was developed as a Java desktop project using:

- **Java 21**
- **JavaFX**
- **IntelliJ IDEA**

The project does not require:

- a backend
- a database
- a Black Desert account
- a connection to the running game
- an external API

Application data is stored locally using:

- **CSV** for the boss schedule
- **Java Properties** for application settings


## Installation and Running

### Windows Release

A ready-to-run Windows version is available under the **Releases** section of this repository.

1. Download the latest `BDOBossTimer-*-Windows.zip`.
2. Extract the ZIP file.
3. Keep the entire extracted folder together.
4. Run:

```text
BDOBossTimer.exe
```

The `app` and `runtime` directories located next to the executable are required for the application to run.

A separate Java installation is **not required** for the packaged Windows release because the necessary Java runtime is included with the application.


### Running From Source

Requirements:

- **JDK 21**
- **Maven**

Clone the repository and open the project directory.

Run the application with:

```bash
mvn javafx:run
```

Build the project with:

```bash
mvn clean package
```


## Specification

### Boss Timer

The main widget displays:

- the next scheduled world boss
- a live countdown until the spawn
- the day and time of the spawn
- the next three upcoming boss spawns
- multiple bosses together if they spawn at the same time

The widget starts near the bottom-right corner of the screen and can be moved freely.


### Notifications

The application can display desktop notifications 60/30/15 minutes before the boss spawning.


### Sound Notifications

Sound notifications can be enabled or disabled.

Several notification sounds are available.

The notification volume can be adjusted in the settings.

### System Tray

Closing the main widget does not terminate the application.

Instead, the application continues running in the Windows system tray so boss notifications can still be received while the widget itself is hidden.

The tray menu provides:

- **Open** – restores the main widget
- **Exit** – completely closes the application


### Always on Top

The widget can optionally remain above other windows using the **Always on top** setting.


### Editable Boss Schedule

The boss schedule can be edited directly from the application.

Each schedule entry contains:

- boss name
- day of the week
- spawn time

Schedule entries can be:

- added
- edited
- removed

### Local Configuration

The application stores its user configuration locally.

On Windows, the files are stored under:

```text
C:\Users\<username>\.bdo-boss-timer\
```

The directory contains:

```text
boss-schedule.csv
settings.properties
```

`boss-schedule.csv` contains the editable weekly boss schedule.

`settings.properties` stores settings such as:

- enabled notification times
- selected notification sound
- notification volume
- always-on-top preference



## Planned Features

Possible features for future versions include:

- stricter time input validation in the schedule editor
- start minimized to system tray
- adjustable widget opacity
- compact mode showing only the next boss and countdown
