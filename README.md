A web scraper that goes through Brightspace and prints out a list of all of the assignments I have due.
## The Problem

I want to make a website scraper that goes through my Brightspace ands gets me a list of all of the homework I have due in the next week or so.

## How It Works

The program will read my Brightspace calendar, find assignments due in the next seven days, and sort them by due date. It will then print the list in the terminal.

![System diagram](docs/diagram.png)

## Tech Stack

- **Language:** Java
- **Libraries:** iCal4j to read calendar data; Playwright for browser access
- **External tools:** Maven to manage libraries

## Setup
Install Java 17 or newer and Maven. Open the project folder in VS Code.
In the Ubuntu terminal, run this from the folder containing `pom.xml`:

```bash
mvn compile dependency:build-classpath -Dmdep.outputFile=target/cp
```
## Usage
Run the tracker from the project folder:

```bash
java -cp "target/classes:$(cat target/cp)" Main
```

On the first run, paste your Brightspace calendar subscription link and press
Enter. The program saves it in `config.properties` for future runs. To change
the link, edit `calendar.url` in that file. Keep the file off GitHub.

The tracker prints timed calendar entries with “ - Due” in the title that are
due in the next seven days. The earliest deadline appears first.

To read a downloaded calendar file, add its path after `Main`:

```bash
java -cp "target/classes:$(cat target/cp)" Main "/path/to/calendar.ics"
```

## Roadmap
-[x] Read calendar data
-[x] Filter and sort deadlines
-[x] Print the weekly overview
-[x] Add some sort of better format for the calendar
## Author

Wayland Xiong
