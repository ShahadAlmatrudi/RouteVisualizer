# Route Visualizer

Route Visualizer is a JavaFX desktop application that visualizes campus routes and schedules in a clear and structured way.  
The project focuses on clean object-oriented design, interface-based architecture, and modular application structure.

## Features
- Visualization of campus routes and paths
- Schedule-based route calculation
- Clean and readable JavaFX user interface
- Separation of responsibilities between logic, rendering, and data access
- Easily extendable design through the use of interfaces

## Technologies Used
- Java
- JavaFX
- Maven
- Java Platform Module System (JPMS)

## Project Structure
- `src/main/java` – Application source code
- `src/main/resources` – UI resources
- `module-info.java` – Java module configuration
- `pom.xml` – Maven project configuration

## Design & Architecture
This project was designed with a focus on clean object-oriented design and maintainable architecture.

- Use of interfaces to decouple core logic from implementations
- Polymorphism to support multiple implementations of route calculation and rendering
- Clear separation between route calculation, rendering, and data repositories
- Modular JavaFX architecture using JPMS for proper dependency management

The design emphasizes readability, extensibility, and separation of concerns rather than reliance on framework-specific patterns.

## How to Run
1. Ensure Java (JDK 17 or compatible) is installed.
2. Open the project in an IDE that supports JavaFX and Maven.
3. Build the project using Maven.
4. Run the main application class to start the program.

## Notes
This project was developed for educational purposes as part of a university course.
