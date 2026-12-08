\# Student Management System



A full-stack \*\*Student \& Course Management System\*\* built with \*\*Java Spring Boot\*\* and \*\*Angular\*\*. Users can manage students and courses, enroll or unenroll students in multiple courses, filter records in real time, and view live enrollment metrics.



\---



\## Tech Stack



\### Backend

\- \*\*Language \& Framework:\*\* Java 21, Spring Boot 4

\- \*\*Data \& Persistence:\*\* Spring Data JPA (Hibernate), H2 In-Memory Database

\- \*\*Validation \& Error Handling:\*\* Jakarta Bean Validation (`@Valid`), Centralized `@RestControllerAdvice`

\- \*\*Testing:\*\* JUnit 5, Mockito, Spring Boot Integration Tests (`RestClient`)



\### Frontend

\- \*\*Framework:\*\* Angular 22, Standalone Components, TypeScript

\- \*\*UI \& Styling:\*\* Angular Material (`MatTable`, `MatTabs`, `MatDialog`, `MatSnackBar`)

\- \*\*State \& Forms:\*\* RxJS Observables, Reactive Forms with Custom Validators, HTTP Error Interceptor



\---



\## Key Features



\- \*\*Full CRUD Operations:\*\* Create, read, update, and delete both \*\*Students\*\* and \*\*Courses\*\*.

\- \*\*Multi-Course Enrollment:\*\* Enroll students in multiple courses via multi-select modal dialogs and unenroll individual courses directly from student course badges.

\- \*\*Tabbed Navigation \& Modal Confirmations:\*\* Separate tabs for Students and Courses, paired with confirmation dialogs before deleting records or discarding unsaved form changes.

\- \*\*Client \& Server Validation:\*\* Real-time Reactive Form validation on the frontend combined with `@Valid` entity constraints and structured HTTP error responses on the backend.

\- \*\*Pre-Populated Sample Data:\*\* Automatically seeds sample courses and enrolled students on startup via `DataSeeder` for immediate testing.



\---



\## Project Structure



```text

student-management-system/

├── README.md

├── backend/                  # Spring Boot REST API

│   ├── pom.xml

│   └── src/

│       ├── main/java/com/example/student\_management\_api/

│       │   ├── config/       # DataSeeder

│       │   ├── controller/   # REST Controllers

│       │   ├── exception/    # GlobalExceptionHandler \& custom exceptions

│       │   ├── model/        # JPA Entities (Student, Course)

│       │   ├── repository/   # Spring Data JPA Repositories

│       │   └── service/      # Business logic \& @Transactional services

│       └── test/java/com/example/student\_management\_api/

│           └── service/      # Unit \& Integration Tests

└── frontend/                 # Angular Web Application

&#x20;   ├── package.json

&#x20;   └── src/app/              # Components, Services, Guards, Interceptors, Models

```



\---



\## Prerequisites



\- \*\*Java 21\*\* and \*\*Maven 3.8+\*\*

\- \*\*Node.js 24\*\* and \*\*npm\*\*

\- \*\*Angular CLI\*\* (`npm install -g @angular/cli`)



\---



\## Setup \& Running on Localhost



\### 1. Clone the Repository

```bash

git clone https://github.com/Userk274/student-management-system.git

cd student-management-system

```



\### 2. Start the Backend (Spring Boot)

Open a terminal in the backend directory and run:

```bash

cd backend

mvn spring-boot:run

```

\- \*\*API Base URL:\*\* `http://localhost:8080`

\- \*\*H2 Database Console:\*\* `http://localhost:8080/h2-console`

&#x20; - \*\*JDBC URL:\*\* `jdbc:h2:mem:studentdb`

&#x20; - \*\*Username:\*\* `sa`

&#x20; - \*\*Password:\*\* \*(leave blank)\*



\### 3. Start the Frontend (Angular)

Open a second terminal in the frontend directory and run:

```bash

cd frontend

npm install

ng serve

```

\- \*\*Application URL:\*\* Open `http://localhost:4200` in your browser.



\---



\## Running Backend Tests



To run all JUnit 5 unit tests and Spring Boot integration tests:

```bash

cd backend

mvn test

```



\---



\## REST API Endpoints



\### Students (`/api/students`)

| Method | Endpoint | Description |

| :--- | :--- | :--- |

| `GET` | `/api/students` | Retrieve all students and their enrolled courses |

| `GET` | `/api/students/{id}` | Retrieve a single student by ID |

| `POST` | `/api/students` | Create a new student |

| `PUT` | `/api/students/{id}` | Update an existing student |

| `DELETE` | `/api/students/{id}` | Delete a student |

| `POST` | `/api/students/{studentId}/courses/{courseId}` | Enroll a student in a course |

| `DELETE` | `/api/students/{studentId}/courses/{courseId}` | Unenroll a student from a course |



\### Courses (`/api/courses`)

| Method | Endpoint | Description |

| :--- | :--- | :--- |

| `GET` | `/api/courses` | Retrieve all courses |

| `GET` | `/api/courses/{id}` | Retrieve a single course by ID |

| `POST` | `/api/courses` | Create a new course |

| `PUT` | `/api/courses/{id}` | Update an existing course |

| `DELETE` | `/api/courses/{id}` | Delete a course |

