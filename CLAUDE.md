# Projekt-Richtlinien für Claude

## MANDATORY: Use td for Task Management

You must run td usage --new-session at conversation start (or after /clear) to see current work.
Use td usage -q for subsequent reads.

## Architektur-Präferenzen

### Vertical Slice Architecture (Vertikaler Schnitt)

**Verwende IMMER vertikale Schnitte statt Layered Architecture.**

Statt nach technischen Layern (domain/, repository/, service/, controller/) zu organisieren, organisiere nach **Domänen/Features**. Alle zusammengehörigen Funktionalitäten einer Domäne gehören in ein gemeinsames Paket.

#### ✅ RICHTIG - Vertical Slice:
```
com/example/todo/
├── todo/
│   ├── Todo.java                    # Entity
│   ├── TodoRepository.java          # Repository
│   ├── TodoService.java             # Service
│   ├── TodoRestController.java      # REST Controller
│   ├── TodoViewController.java      # View Controller
│   ├── TodoRequest.java             # DTO
│   ├── TodoResponse.java            # DTO
│   └── TodoNotFoundException.java   # Exception
├── user/                            # Weitere Features analog
│   ├── User.java
│   ├── UserRepository.java
│   └── ...
└── shared/                          # Nur wirklich geteilte Komponenten
    └── config/
        └── GlobalExceptionHandler.java
```

#### ❌ FALSCH - Layered Architecture:
```
com/example/todo/
├── domain/
│   ├── Todo.java
│   └── User.java
├── repository/
│   ├── TodoRepository.java
│   └── UserRepository.java
├── service/
│   ├── TodoService.java
│   └── UserService.java
└── controller/
    ├── TodoRestController.java
    └── UserRestController.java
```

### Vorteile dieser Struktur

1. **Domänen-basierte Zerlegung:** Klare Grenzen zwischen Features
2. **Modularisierung:** Einfaches Extrahieren eines Features in separates Modul
3. **Kohäsion:** Zusammengehöriger Code liegt zusammen
4. **Navigation:** Alles zu einem Feature ist an einem Ort
5. **Team-Parallelisierung:** Verschiedene Teams können an verschiedenen Slices arbeiten

### Shared Package

Nur wirklich **geteilte Komponenten** kommen in `/shared/`:
- Globale Exception Handler
- Cross-Cutting Configurations (Security, Web Config)
- Gemeinsame Utilities (falls wirklich nötig)

**Wichtig:** Vermeide zu viele Shared Components - lieber dupliziere etwas Code als vorzeitige Abstraktion.

## Anwendung auf dieses Projekt

Für die Todo-Applikation:
```
src/main/java/com/example/todo/
├── TodoApplication.java
├── todo/
│   ├── Todo.java
│   ├── TodoRepository.java
│   ├── TodoService.java
│   ├── TodoRestController.java
│   ├── TodoViewController.java
│   ├── TodoRequest.java
│   ├── TodoResponse.java
│   └── TodoNotFoundException.java
└── shared/
    └── exception/
        └── GlobalExceptionHandler.java
```

Test-Struktur folgt der gleichen Logik:
```
src/test/java/com/example/todo/
├── TodoApplicationTests.java
└── todo/
    ├── TodoRepositoryTest.java
    ├── TodoServiceTest.java
    ├── TodoRestControllerTest.java
    ├── TodoViewControllerTest.java
    └── TodoIntegrationTest.java
```
