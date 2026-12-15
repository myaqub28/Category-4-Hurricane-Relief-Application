# Category-4-Hurricane-Relief-Application

The Hurricane Relief Application is designed to bring important hurricane-relief information and coordination tools into one system. The application supports residents and hurricane victims, relief volunteers, and relief coordinators by providing access to hurricane information, shelters, relief resources, relief requests, and relief assignments.

## Key Features

- Browse saved shelters and view their status, available beds, supplies, and locations.
- Filter nearby shelters using a saved user location when available.
- View current Atlantic storm information from the National Hurricane Center on an interactive map.
- Create and manage relief requests and view volunteer assignments.
- Get driving routes and step-by-step directions to selected shelters.
- Access shelter information, shelter maps, and hurricane updates without signing in.
- Store application data using JSON persistence.

## Technologies

Java, JavaFX, Maven, JSON, Jackson, JUnit, Leaflet, OpenStreetMap, HeiGIT/openrouteservice, Git, and GitHub.

## Screenshots

### Explore Services

![Explore Services](docs/screenshots/explore-services.png)

### Shelter Map and Driving Directions

![Shelter map with a driving route and written directions](docs/screenshots/shelter-map.png)

### Nearby Shelters

![Shelter listings with status, available beds, and supplies](docs/screenshots/nearby-shelters.png)

## My Contributions — Muhammad Yaqub

As part of a four-person team, I contributed to the following features:

- Developed and refined the My Assignments, Assignment Details, Report an Issue, Nearby Hurricane Updates, Nearby Shelters, and Shelter Location Map screens.
- Integrated National Hurricane Center storm updates with the shared interactive map.
- Improved shelter markers and information popups, driving-route display, and written driving directions using the existing mapping services.
- Connected screen navigation and introduced reusable footer styling.
- Contributed to Java/JavaFX controllers, backend data integration, and automated testing while collaborating through Git and GitHub.

## Running Locally

Install a JDK and Maven, then run these commands from the repository root:

```sh
cd hurricane-relief-application
mvn test
mvn javafx:run
```
Alternatively, in VS Code, open the repository root folder, select **Run Hurricane Relief** in the **Run and Debug** panel, and click the green Run button.

The project targets Java 11 and uses JavaFX 13; development also used JDK 24.

Set the `MAP_API_KEY` environment variable to your own key for the configured HeiGIT services before launching to enable address lookup and driving routes. Do not commit your key. The National Hurricane Center feed does not require this key.

Shelter availability comes from saved application data rather than a live shelter-inventory service. Storm observations, map tiles, address lookup, and routing require an internet connection.


## Documents

- [Requirements](docs/requirements.pdf)
- [UML Class Diagram](docs/uml-class-diagram.pdf)
- [UML Sequence Diagram 1](docs/sequence1.pdf)
- [UML Sequence Diagram 2](docs/sequence2.pdf)
- [Prototype - Version 1](docs/prototype-version1.pdf)
- [Prototype - Presentation](docs/prototype-presentation.pdf)
- [Prototype - Version 2](docs/prototype-version2.pdf)

## Presentation Video
- [Watch our Hurricane Relief Application presentation](https://youtu.be/XigllPkr-Wg)

## Prototype - Version 1 Video
- [Watch our Hurricane Relief Application Prototype - Version 1](https://youtu.be/_cDFVlegTvE)

## Prototype - Version 2 Figma
- [View our Hurricane Relief Application Prototype - Version 2](https://www.figma.com/design/YhYHh4uyx1JlopRX5SrBoN/Untitled?node-id=320-7&t=ZXiXjzhhVGgG9MLQ-0)

## Prototype - Version 2 Video
- [Watch our Hurricane Relief Application Prototype - Version 2](https://youtu.be/n1XGVy3wW-I)

## Creating a GUI - Video
- [Watch our Hurricane Relief Application GUI Demo](https://youtu.be/HpMQGidVgZ0)

## JSON Data

Project JSON data files are stored in the `hurricane-relief-application/src/main/java/com/model/json/` folder.

## SCRUM Board

- [SCRUM Board](https://github.com/users/myaqub28/projects/1/views/1)

## Team Members

- Dylan Patel
- Muhammad Yaqub
- Myra Walker
- Paterson Tia
