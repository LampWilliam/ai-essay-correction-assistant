# AI Essay Grading Assistant

AI Essay Grading Assistant is an Android mobile application powered by artificial intelligence, designed to help students and writing enthusiasts quickly complete essay grading, scoring, and improvement suggestions. This project integrates multiple technologies—including OCR text recognition, natural language processing-based scoring, and radar chart visualization—to provide comprehensive essay analysis services.

## Project Overview

This project adopts an MVVM architecture and is developed using a hybrid of Kotlin and Java. It uses Room as a local database to store user data and grading records, and communicates with the backend AI service via Retrofit. The application supports both Chinese and English essays, comprehensively evaluating four dimensions: grammatical accuracy, sentence fluency, content logic, and style/vocabulary, while providing specific rewriting examples and full original text feedback.

Key features include user registration and login, essay submission and grading, history viewing, and OCR photo recognition. Grading results are presented in structured data format, including dimension-specific scores, overall scores, summary comments, and radar chart visualizations, enabling users to intuitively understand their writing proficiency and target improvements.

## Technology Stack

The project utilizes the following core frameworks and libraries:

**Network Communication**: Retrofit 2.9.0 + OkHttp 4.12.0 for HTTP communication with the AI grading service; Gson is used for JSON serialization.  
**Local Storage**: Room 2.6.1 provides object-relational mapping for lightweight storage of user information and grading records.  
**UI Components**: Material Design components, SwipeRefreshLayout, and RadarChart (MPAndroidChart) enable a modern interface and chart visualization.  
**Permissions and Camera**: Activity Result API and CameraX (or system camera) implement photo capture and OCR recognition.  
**JSON Parsing**: Gson 2.10.1 handles complex nested JSON data returned by the AI service.

## Project Structure

The project follows the standard Android application directory structure with the following main modules:

```
app/src/main/java/com/example/essayassistant/
├── MainActivity.java          # Application entry Activity
├── dao/                       # Data Access Object layer
│   ├── EssayDao.java         # Essay record data access interface
│   └── UserDao.java          # User data access interface
├── db/                        # Database module
│   └── AppDatabase.java      # Room database configuration and instance management
├── model/                     # Data model layer
│   ├── CorrectionResult.java # Grading result entity class
│   ├── EssayRecord.java      # Essay record entity class
│   └── User.java             # User entity class
├── network/                   # Network module
│   ├── EssayApiService.java  # API service interface definition
│   └── NetworkClient.java    # Retrofit client wrapper
└── ui/                        # UI layer
    ├── HomeActivity.java     # Home screen
    ├── LoginActivity.java    # Login screen
    ├── RegisterActivity.java # Registration screen
    ├── EssayInputActivity.java   # Essay input and submission
    ├── EssayHistoryActivity.java # Grading history list
    ├── EssayHistoryAdapter.java  # History list adapter
    └── ResultActivity.java   # Grading result display
```

## Features

**User Authentication Module**: Provides full registration and login functionality. User information is stored in the local database with persistent authentication state. Password confirmation is enforced during registration, and credentials are validated during login before redirecting to the home screen.

**Essay Grading Module**: Users can input essay content and select grade level (elementary, middle, high, university) and language type (Chinese or English). The system concatenates the input with prompt templates and submits them via API to the AI grading service. Grading requests are executed asynchronously to prevent UI thread blocking.

**OCR Photo Recognition**: The app integrates camera capture and text recognition. Users can directly photograph handwritten essays, and the system automatically extracts text from the image and populates the input field, enhancing usability.

**Grading Result Display**: After grading, results are displayed across multiple dimensions: overall score, dimension-specific scores (grammar, fluency, logic, style), radar chart visualization, summary comments, rewriting examples, and full original text feedback. Users can intuitively compare performance across dimensions using the radar chart.

**History Management**: All grading records are automatically saved to the local database and可 viewed in chronological order. The history list displays titles, preview content, and timestamps; clicking any entry reveals detailed grading results.

## Environment Setup

### Development Requirements

- Android Studio Arctic Fox (2020.3.1) or later
- JDK 11 or higher
- Gradle 7.x series
- Android SDK 24 (Android 7.0) or higher target

### Dependency Configuration

The project uses Gradle for build management. Key dependencies are declared in `app/build.gradle`, including AndroidX core libraries, Material Design components, Room database, Retrofit networking, and MPAndroidChart. The Gradle Wrapper is pre-configured, allowing builds via the `gradlew` command.

### Build and Run

1. Clone the project locally: `git clone https://gitee.com/hsnvhdhh/ai-essay-correction-assistant.git`
2. Open the project root directory in Android Studio
3. Wait for Gradle synchronization to complete
4. Connect a physical device or launch an emulator
5. Click the run button or execute `./gradlew installDebug` to install and deploy

## Usage Instructions

### Registration and Login

First-time users must register. Enter a username and password (with confirmation), then click Register to create an account. Upon successful registration, the app automatically redirects to the login screen. Use the newly registered credentials to log in and access the home screen. Login sessions persist until the user manually logs out or clears app data.

### Submitting an Essay for Grading

After logging in, navigate to the home screen and tap the appropriate button to enter the essay input interface. Type or paste your essay content manually, or use photo recognition to auto-fill the field. Select the corresponding grade level and language (Chinese or English), then click Submit to send the grading request. Upon completion, the app automatically navigates to the results page displaying detailed feedback.

### Viewing History Records

Access the history section from the home screen or sidebar to view all past grading records. Entries are listed in reverse chronological order, showing titles, previews, and timestamps. Click any record to view the complete grading result, including dimension scores and rewriting suggestions.

## API Configuration

The application configures network request parameters in `NetworkClient.java`. The current BASE_URL points to the backend AI grading service; ensure network connectivity and server availability. To modify the API endpoint or add request headers/interceptors, adjust this file accordingly.

Grading requests use the POST method, submitting JSON parameters including essay content, title, grade level, and language type. The server responds with a JSON-formatted grading result containing dimension scores and comments. The `CorrectionResult.java` model class defines the mapping between JSON fields and Java properties to ensure accurate data parsing.

## Database Structure

The app uses Room to persistently store two types of data:

**User Table**: Stores user ID, username, and encrypted password for authentication.  
**EssayRecord Table**: Stores essay content, grading result in JSON format, creation timestamp, essay type, and title. Each record is linked to a user ID, enabling historical queries and management.

The database is created as a singleton via `AppDatabase.getInstance(Context)`, ensuring a shared connection across the entire app. DAO interfaces define CRUD operations for data access.

## Permissions

The app requests the following runtime permissions:

- **Camera Permission**: Required to capture essay images for OCR text recognition.  
- **Storage Read Permission**: Needed to read images from the gallery for recognition.

Permission requests are handled uniformly in `EssayInputActivity`. A permission dialog is triggered the first time the camera function is used. If denied, the app provides user-friendly prompts without affecting manual text input functionality.

## Contribution Guidelines

This is an open-source project. Developers are welcome to submit Issues or Pull Requests. Before submitting code, please adhere to the following guidelines:

- Follow official Android Java/Kotlin coding standards.  
- Run `./gradlew lint` for static analysis prior to submission.  
- Ensure test cases cover new functionality logic paths to maintain existing feature stability.  
- Use clear Chinese or English commit messages describing changes and their rationale.

## License

This project currently does not include a LICENSE file. If you wish to use this code, please contact the project owner to obtain authorization. Do not use this project for commercial purposes or public release without explicit permission.

---

For any questions or suggestions, please submit an Issue via the Gitee platform.