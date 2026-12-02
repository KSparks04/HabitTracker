# Habitual: Full-Stack Habit Tracker & Analytics Platform (In Progress)

> ⚠️ **Project Status:** Backend API is fully fleshed out and secured. Frontend UI components and dashboard integration are currently under active development.

A full-stack habit tracking application designed to help users build consistency, track daily habits, and visualize long-term progress. Built with a modern **React** frontend, a secure **Java Spring Boot** REST API backend, and **PostgreSQL**, with a containerized backend deployment using **Docker**.

[**Live Demo**](https://habitual-hqc2gphwgwc7bgbp.canadaeast-01.azurewebsites.net/)

[![](https://skillicons.dev/icons?i=azure&perline=3)](https://skillicons.dev)

![Java Spring Boot](https://img.shields.io/badge/Backend-Spring_Boot_3.x-brightgreen?style=flat-square&logo=springboot)
![PostgreSQL](https://img.shields.io/badge/Database-PostgreSQL-blue?style=flat-square&logo=postgresql)
![Security](https://img.shields.io/badge/Security-Spring_Security_%2B_JWT-red?style=flat-square&logo=jsonwebtokens)
![Status](https://img.shields.io/badge/Status-Active_Development-yellow?style=flat-square)
## ✨ Current Implementation Status

### **Backend (Fully Functional & Tested)**
* **Secure Authentication:** Implements user registration and authentication using **Spring Security** and **JWT (JSON Web Tokens)** with encrypted password hashing (`BCrypt`).
* **RESTful API Architecture:** Complete CRUD endpoints for habits, custom completion logging, and preset templates.
* **Habit Analytics:** Tracks completion history, current streaks, longest streaks, and weekly activity.
* **Relational Database Design:** Fully structured PostgreSQL schema managing users, habits, logs, and template relationships via Spring Data JPA.

### **Frontend (Under Construction)**
* **React & TypeScript:** Component-driven frontend architecture with reusable UI components.
* **Tailwind CSS:** Responsive styling and interactive dashboard components.
* **API Integration:** Connects frontend components to backend REST endpoints using Axios.
* **Habit Management:** Create, edit, delete, and track habits, with customizable icons, colours, and frequencies.

### **Testing**
* **Automated Tests:** Unit and controller testing using JUnit 5, Mockito, and Spring Boot Test.
* **API Testing:** Uses MockMvc to simulate HTTP requests and verify controller endpoint behaviour.
* **Service Testing:** Tests business logic and service-layer interactions with mocked dependencies.

### **Deployment & Infrastructue**
* **Docker**: Containerizes the Spring Boot backend for consistent deployment.
* **Cloud Deployment:** Deployed the application using Microsoft Azure App Service.
 
* **Environment Configuration:** Uses application configuration and environment variables to separate deployment settings from application code.

### **Tech Stack**
|      Category     |              Technologies              |   
|:-----------------:|:--------------------------------------:|
| Frontend          | React, TypeScript, Tailwind CSS, Axios |   
| Backend           | Java, Spring Boot, Spring Security     |   
| Database          | PostgreSQL, Spring Data JPA            |   
| Authentication    | JWT, BCrypt                            | 
| Testing           | JUnit 5, Mockito, MockMvc              |  
| Deployment        | Docker, Microsoft Azure                |  
| Development Tools | Git, GitHub, Maven                     | 


