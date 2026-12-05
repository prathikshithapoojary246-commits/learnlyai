# AI-Powered Personal Learning Coach

A beginner-friendly full-stack Java Spring Boot project. It includes a responsive frontend, REST backend layers (controller, model, repository, service), and a built-in H2 database.

## Requirements
- Java JDK 17 or later
- Apache Maven 3.6+ (or VS Code with the Extension Pack for Java and Maven support)
- Internet connection on the first run so Maven can download dependencies

**You do not need MySQL or MySQL Workbench.** H2 is an embedded database. It is created automatically in the project's `data` folder when the app starts.

## Run in VS Code
1. Extract the ZIP file.
2. Open the extracted `AI-Powered-Personal-Learning-Coach` folder in VS Code.
3. Install **Extension Pack for Java** (if not already installed).
4. Open Terminal → New Terminal.
5. Check Java and Maven: `java -version` and `mvn -version`.
6. Run: `mvn spring-boot:run`
7. Open: http://localhost:8080

Stop the app with `Ctrl + C`.

## Features
- Dashboard with subject count, completed study sessions and total study time
- Add and delete subjects with level, progress and target hours
- Log study sessions with topic, duration and notes
- Recent study history
- AI chat box: a floating chat button on every page plus the full coach page (Claude-powered when an API key is set, local coach otherwise)
- Analytics page with charts: study time (7 days), time by subject, subject progress, quiz score trend
- Calm study scenes (Calm sky, Forest calm, Deep night, Warm library) and a Focus mode that shrinks the sidebar and hides distractions
- Personal study coach with guidance for timetables, revision, motivation and exam preparation
- Responsive soft-blue and white interface with a consistent design system
- Responsive layout for laptop and mobile

## About the AI coach
The coach has two modes and switches automatically:
- **Claude AI mode:** set the `ANTHROPIC_API_KEY` environment variable before starting the app. The chat then remembers the conversation and knows your subjects, progress and recent study sessions. The model defaults to `claude-sonnet-5-5` and can be changed with `COACH_MODEL`.
  - Windows (PowerShell): `$env:ANTHROPIC_API_KEY="your-key"; mvn spring-boot:run`
  - macOS/Linux: `ANTHROPIC_API_KEY=your-key mvn spring-boot:run`
- **Local mode (default):** with no key, or if the AI service cannot be reached, a built-in rule-based coach answers. It works offline with no account.

The API key stays on the server and is never sent to the browser.

## Database
H2 database file is stored under `./data/learningcoachdb` and persists between runs. Optional H2 console:
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:file:./data/learningcoachdb;AUTO_SERVER=TRUE`
- Username: `sa`
- Password: leave blank

## Project structure
```
src/main/java/com/learningcoach/
  controller/ApiController.java
  dto/
  model/Subject.java
  model/StudySession.java
  repository/
  service/
  LearningCoachApplication.java
src/main/resources/
  application.properties
  static/index.html
  static/style.css
  static/app.js
```

## API endpoints
- `GET /api/dashboard`
- `GET /api/subjects`
- `POST /api/subjects`
- `DELETE /api/subjects/{id}`
- `GET /api/sessions`
- `POST /api/sessions`
- `POST /api/coach/ask` (body: `question`, optional `history`)
- `GET /api/coach/status`
- `GET /api/analytics`

## Troubleshooting
- If `mvn` is not recognized, install Maven and add its `bin` folder to PATH, or use the Maven wrapper if you add one to the project.
- If port 8080 is already in use, close the other app or change `server.port` in `application.properties`.
- If the first run fails while downloading dependencies, check your internet connection and run `mvn spring-boot:run` again.


## Advanced subject- and topic-wise quiz module
- Select a subject, then choose a topic within that subject.
- Current subjects: Mathematics, Science, Java, and C Programming.
- Current topics include Algebra, Calculus, Probability, Physics, Chemistry, Biology, Core Java, OOP & Collections, Pointers & Memory, and Functions & Arrays.
- Each topic has a focused advanced-level multiple-choice assessment.
- See your score, the correct answer, and a short explanation for each question.
- Recent assessment history is stored in the browser using local storage.

### Quiz API
- `GET /api/quiz/subjects`
- `GET /api/quiz/topics?subject=Mathematics`
- `GET /api/quiz/questions?subject=Mathematics&topic=Algebra&difficulty=Advanced`
- `POST /api/quiz/submit`


## Charts
Charts use Chart.js, loaded from a CDN, so the browser needs an internet connection the first time the page loads.
