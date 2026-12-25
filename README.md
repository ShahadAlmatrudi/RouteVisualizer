<div align="center">

# Route Visualizer

See a student's day on the campus map: where each class is,<br>how far the walk is, and whether the break is long enough.

<img src="https://github.com/ShahadAlmatrudi/RouteVisualizer/actions/workflows/tests.yml/badge.svg?branch=main" alt="Tests">
<img src="https://img.shields.io/badge/Java-17%2B-3E4A2F" alt="Java 17 or newer">
<img src="https://img.shields.io/badge/JavaFX-55633F" alt="JavaFX">
<img src="https://img.shields.io/badge/Apache_POI-55633F" alt="Apache_POI">

</div>

![A day with four classes drawn on the campus map](docs/route.png)

## What it does

- Finds sections by course code, title or CRN, or takes a pasted list of CRNs
- Draws each day's route in the order the classes start
- Shows the walking distance, walking time and break between classes
- Points out breaks that are shorter than the walk, and classes that overlap
- Says when a building is not on the map, instead of leaving the class out

## Find a course

Search by code, title or CRN, and pick the section you want.

![Searching for a course](docs/search.png)

## Run it

You need Java 17 or newer.

```bash
./mvnw javafx:run
```

Run the tests with `./mvnw test`.

## How it is built

| Part | Job |
| --- | --- |
| `ExcelScheduleReader` | Reads the term schedule from a spreadsheet with Apache POI |
| `ScheduleRepository` | Finds sections and searches them |
| `BuildingLocator` | Knows building outlines, loaded from `buildings.csv` |
| `RouteCalculator` | Puts classes in order and measures the walks between them |
| `MapView`, `MainView` | Draw the map and the side panel |
| `AppController` | Connects the parts |

The repository, locator and calculator are interfaces, so each can be replaced or tested on its own.

Distances are straight lines between building centres at 75 m a minute, so a real walk takes a little longer. The map covers the main academic buildings only.

Made with Java, JavaFX, Apache POI, Maven and JUnit. It began as university coursework.
