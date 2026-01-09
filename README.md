# Tunisair — Flight Operations Desktop App (JavaFX)

Tunisair is a JavaFX desktop application for managing airline operations: flights, aircraft, pilots/crew, scheduling, search, and interactive statistics.

It’s built with **JavaFX (FXML)**, a **MySQL** database backend, and a modern UI stack (**BootstrapFX** + **Ikonli**). Statistics are rendered with **ECharts** inside a JavaFX **WebView**.

---

## Features

- **Authentication** (Agent role) with session handling
- **Dashboard** with live date/time and navigation
- **Flights management** (CRUD) with relations:
  - aircraft assignment
  - pilot + optional co‑pilot assignment
  - crew (equipage) membership
  - passenger count + status + flight hours
- **Scheduling wizard** (multi-step flow)
- **Flight calendar** view + details popup
- **Search** flights
- **Statistics** dashboard (interactive charts)
  - flights per day
  - occupancy rate
  - top destinations
  - personnel distribution
  - pilot flight hours
  - flights per aircraft
  - average passengers per flight
  - cancelled flights per day

---

## Screenshots

> Images are stored in the `screens/` folder.

![Screenshot](screens/download.png)
![Screenshot](screens/download1.png)
![Screenshot](screens/download2.png)
![Screenshot](screens/download3.png)
![Screenshot](screens/Screenshot%202026-01-09%20184241.png)

---

## Tech Stack

- **Java** (module-based project)
- **JavaFX 17**: `javafx-controls`, `javafx-fxml`, `javafx-web`
- **Maven** + Maven Wrapper (`mvnw.cmd`)
- **MySQL 8** (`mysql-connector-java`)
- **Jackson** (`jackson-databind`, `jackson-datatype-jsr310`)
- **BootstrapFX** (styling) + **Ikonli FontAwesome5** (icons)
- **ECharts** (charts inside WebView)

---

## Project Structure

Main folders:

- `src/main/java/com/example/tunisair/`
  - `MainApp.java`: JavaFX entry point
  - `Controller/`: UI controllers
  - `DAO/`: database access layer
  - `Model/`: domain models
  - `Service/`: business services
  - `Util/`: helpers (DB connection, session, password hashing)
- `src/main/resources/com/example/tunisair/`
  - `fxml/`: views (FXML)
  - `css/`: UI styles
  - `images/`: UI assets
  - `echarts_stats.html`: ECharts dashboard

---

## Requirements

- **JDK 23** (the `pom.xml` is configured with `source/target=23`)
- **MySQL** running locally

> If you prefer JDK 17/21, update the Maven compiler plugin configuration in `pom.xml`.

---

## Database Setup (MySQL)

### 1) Connection configuration

The app connects using the hardcoded settings in:

- `src/main/java/com/example/tunisair/Util/ConnexionDB.java`

Default values:

- URL: `jdbc:mysql://localhost:3306/tunisairdb`
- User: `root`
- Password: *(empty)*

Update them to match your local MySQL setup.

### 2) Minimal schema (starter)

This repository does **not** include a `.sql` dump. Below is a minimal schema aligned with the DAO queries.

```sql
CREATE DATABASE IF NOT EXISTS tunisairdb;
USE tunisairdb;

-- Users for authentication
CREATE TABLE IF NOT EXISTS users (
  id           VARCHAR(32) PRIMARY KEY,
  username     VARCHAR(100) NOT NULL,
  email        VARCHAR(190) NOT NULL UNIQUE,
  password_hash CHAR(64) NOT NULL, -- SHA-256 hex
  role         VARCHAR(20) NOT NULL,
  created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Aircraft
CREATE TABLE IF NOT EXISTS avion (
  id              VARCHAR(32) PRIMARY KEY,
  immatriculation VARCHAR(50) NOT NULL,
  marque          VARCHAR(80),
  modele          VARCHAR(80),
  capacite        INT NOT NULL,
  statut          VARCHAR(30),
  image           VARCHAR(255)
);

-- Pilots
CREATE TABLE IF NOT EXISTS pilote (
  id                    VARCHAR(32) PRIMARY KEY,
  nom                   VARCHAR(80) NOT NULL,
  prenom                VARCHAR(80) NOT NULL,
  numero_licence         VARCHAR(80),
  heures_vol             INT DEFAULT 0,
  date_obtention_licence DATE
);

-- Personnel / cabin crew
CREATE TABLE IF NOT EXISTS personnel (
  id                VARCHAR(32) PRIMARY KEY,
  nom               VARCHAR(80) NOT NULL,
  prenom            VARCHAR(80) NOT NULL,
  type              VARCHAR(50) NOT NULL,
  langue_parlee     VARCHAR(80),
  formation_secours BOOLEAN DEFAULT FALSE
);

-- Crew container
CREATE TABLE IF NOT EXISTS equipage (
  id VARCHAR(32) PRIMARY KEY
);

-- Crew membership
CREATE TABLE IF NOT EXISTS equipage_personnel (
  equipage_id  VARCHAR(32) NOT NULL,
  personnel_id VARCHAR(32) NOT NULL,
  PRIMARY KEY (equipage_id, personnel_id),
  FOREIGN KEY (equipage_id) REFERENCES equipage(id),
  FOREIGN KEY (personnel_id) REFERENCES personnel(id)
);

-- Flights
CREATE TABLE IF NOT EXISTS vol (
  id          VARCHAR(32) PRIMARY KEY,
  code        VARCHAR(32) NOT NULL,
  origine     VARCHAR(80) NOT NULL,
  destination VARCHAR(80) NOT NULL,
  date_depart DATETIME NOT NULL,
  date_arrivee DATETIME NOT NULL,
  avion_id    VARCHAR(32),
  equipage_id VARCHAR(32),
  pilote_id   VARCHAR(32),
  pilote2_id  VARCHAR(32),
  passengers  INT DEFAULT 0,
  statut      VARCHAR(30),
  heures_vol  INT DEFAULT 0,
  FOREIGN KEY (avion_id) REFERENCES avion(id),
  FOREIGN KEY (equipage_id) REFERENCES equipage(id),
  FOREIGN KEY (pilote_id) REFERENCES pilote(id),
  FOREIGN KEY (pilote2_id) REFERENCES pilote(id)
);

-- Busy/availability tracking (used by scheduling)
CREATE TABLE IF NOT EXISTS pilote_busy_period (
  pilote_id VARCHAR(32) NOT NULL,
  start_time DATETIME NOT NULL,
  end_time   DATETIME NOT NULL,
  INDEX(pilote_id),
  FOREIGN KEY (pilote_id) REFERENCES pilote(id)
);

CREATE TABLE IF NOT EXISTS personnel_busy_period (
  personnel_id VARCHAR(32) NOT NULL,
  start_time DATETIME NOT NULL,
  end_time   DATETIME NOT NULL,
  INDEX(personnel_id),
  FOREIGN KEY (personnel_id) REFERENCES personnel(id)
);
```

### 3) Create an agent account

Authentication expects a **user with `role='AGENT'`** and a `password_hash` stored as **SHA‑256 hex**.

The hashing logic is implemented in:

- `src/main/java/com/example/tunisair/Util/PasswordUtil.java`

Example (replace values with your own):

```sql
-- password_hash must be SHA-256 hex of the plaintext password
INSERT INTO users (id, username, email, password_hash, role)
VALUES ('U0001', 'Agent', 'agent@tunisair.tn', '<sha256_hex_here>', 'AGENT');
```

---

## Run Locally (Windows)

From the project root:

```powershell
./mvnw.cmd clean javafx:run
```

If Maven downloads dependencies the first time, the first run can take a minute.

---

## Build

```powershell
./mvnw.cmd clean package
```

---

## Tests

```powershell
./mvnw.cmd test
```

Note: `src/test/java` currently contains placeholder test classes (no assertions yet).

---

## Notes / Known Gaps

- The dashboard navigation references some views that may not exist in `src/main/resources/com/example/tunisair/fxml/` (e.g. `PassagerView.fxml`, `RapportsView.fxml`, `StatistiquesView.fxml`). If clicked, those routes may fail until the views are added or the filenames are aligned.
- Stats are rendered via WebView + a CDN ECharts script; if your environment blocks external CDN access, the charts may not load.

---

## License

No license file is currently provided. Add a `LICENSE` if you plan to distribute this project.
