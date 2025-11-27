# ToDo List Management System

## Project Overview
A comprehensive ToDo List Management System built using Core Java that demonstrates OOP principles, exception handling, file I/O operations, collections framework, and multithreading.

## Features
- User authentication (Login/Register)
- Add, view, update, and delete tasks
- Filter tasks by status, priority, and category
- Automatic reminder system for due tasks (multithreading)
- CSV-based data persistence
- Generate task reports with statistics

## Core Java Concepts Implemented

### 1. Object-Oriented Programming (OOP)
- **Classes & Objects**: Task, User, TaskService, UserService
- **Encapsulation**: Private fields with getters/setters
- **Inheritance**: Custom exceptions extend Exception class
- **Polymorphism**: Method overriding (toString methods)
- **Abstraction**: Service layer abstracts business logic

### 2. Exception Handling
- Custom exceptions: TaskNotFoundException, InvalidTaskDataException, UserNotFoundException, DuplicateUserException
- Try-catch-finally blocks throughout the application
- Proper error messages and handling

### 3. File Handling (I/O)
- FileReader and BufferedReader for reading CSV files
- FileWriter and BufferedWriter for writing CSV files
- File operations in FileManager utility class

### 4. CSV File Operations
- Reading structured data using String.split(",")
- Writing data in CSV format
- Parsing and formatting LocalDateTime for storage

### 5. Collections Framework
- HashMap for efficient task and user lookup
- ArrayList for storing and returning lists of tasks
- Stream API for filtering and counting

### 6. Multithreading
- ReminderThread implements Runnable
- Background thread checks for due tasks every minute
- Thread synchronization and lifecycle management

### 7. Streams and Lambda Expressions
- Filtering tasks by status, priority, category
- Counting tasks for report generation
- Collecting filtered results

## Project Structure
```
src/
├── model/
│   ├── Task.java          # Task entity
│   └── User.java          # User entity
├── service/
│   ├── TaskService.java   # Task business logic
│   ├── UserService.java   # User authentication
│   └── ReminderThread.java # Background reminder thread
├── util/
│   ├── FileManager.java   # File I/O operations
│   └── CustomExceptions.java # Custom exception classes
└── main/
    └── ToDoListApp.java   # Main application entry point

data/
├── tasks.csv              # Task data storage
└── users.csv              # User data storage
```

## How to Run

### Compile:
```bash
javac -d bin src/model/*.java src/util/*.java src/service/*.java src/main/*.java
```

### Run:
```bash
java -cp bin main.ToDoListApp
```

## Usage Guide

1. **First Time**: Register a new user account
2. **Login**: Use your credentials to access the system
3. **Add Tasks**: Create tasks with title, description, priority, due date, and category
4. **Manage Tasks**: View, filter, update status, or delete tasks
5. **Reports**: Generate statistics about your tasks
6. **Reminders**: Background thread automatically alerts for due tasks

## Sample Data Format

### tasks.csv
```
1,Complete Project,Finish Java project,HIGH,PENDING,2024-11-26T10:00:00,2024-11-30T18:00:00,Academic
```

### users.csv
```
1,john_doe,password123,john@email.com
```

## Key Learning Outcomes
- File-based data persistence without databases
- Exception handling for robust applications
- Multithreading for background operations
- Collections framework for data management
- Stream API for functional programming
- OOP principles in real-world application

## Authors
[Your Group Members Names]

## Submission Date
[Date]
