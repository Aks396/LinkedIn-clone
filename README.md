# 🔗 LinkedIn Clone — Enterprise Microservices Application

A high-performance, container-ready clone of LinkedIn built using a **Spring Cloud Microservices Backend** architecture and a modern **Next.js Frontend**. 

This application demonstrates professional web development patterns, including decentralized data management, real-time messaging, centralized configuration, and responsive UI design resembling LinkedIn's modern interface.

---

## 🏗️ Architecture Overview

The system is designed as a distributed set of microservices communicating asynchronously and registering with a central discovery server.

```mermaid
graph TD
    Client[Next.js Frontend] <--> |HTTP / WebSockets| Gateway[Spring Cloud API Gateway]
    Gateway <--> Discovery[Eureka Service Discovery]
    
    %% Services
    Gateway --> Auth[Auth Service]
    Gateway --> Profile[Profile Service]
    Gateway --> Network[Network Service]
    Gateway --> Feed[Feed Service]
    Gateway --> Msg[Messaging Service]
    Gateway --> Job[Job Service]
    
    %% Config & Persistence
    Auth & Profile & Network & Feed & Msg & Job -.-> |Fetch Configuration| Config[Spring Cloud Config Server]
    
    subgraph Databases
        AuthDB[(Auth MySQL)]
        ProfileDB[(Profile MySQL)]
        NetworkDB[(Network MySQL)]
        FeedDB[(Feed MySQL)]
        MsgDB[(Messaging MySQL)]
        JobDB[(Job MySQL)]
    end
    
    Auth ---> AuthDB
    Profile ---> ProfileDB
    Network ---> NetworkDB
    Feed ---> FeedDB
    Msg ---> MsgDB
    Job ---> JobDB
```

---

## 🚀 Tech Stack

### **Frontend (linkedin-frontend)**
* **Framework**: Next.js 15+ (App Router, Client/Server Components)
* **Styling**: Tailwind CSS & Lucide Icons (Vanilla UI components matching LinkedIn's design system)
* **State Management**: Zustand
* **Data Fetching**: TanStack React Query (Cache synchronization & optimistic updates)
* **Real-time communication**: StompJS & WebSockets for instant messaging

### **Backend Microservices**
* **Language**: Java 17
* **Framework**: Spring Boot 3.2+ & Spring Cloud (2023.0+)
* **Security**: Spring Security + Stateless JWT Authentication
* **Database**: MySQL with Hibernate/JPA
* **Migration**: Flyway DB Migration for automatic schema versioning
* **Service Discovery**: Netflix Eureka
* **API Gateway**: Spring Cloud Gateway (handling routing, CORS, and JWT pre-filtering)
* **Config Management**: Spring Cloud Config Server for centralized externalized configurations

---

## 📂 Project Structure

```bash
├── api-gateway/          # Spring Cloud Gateway (Routing & Security Verification)
├── common-dto/           # Shared Java DTOs package reused across microservices
├── config-server/        # Spring Cloud Config Server (Centralized properties)
├── service-discovery/    # Netflix Eureka Discovery Server
├── services/             # Core Microservices
│   ├── auth-service/     # Handles Sign Up, Login, JWT Generation & Validation
│   ├── feed-service/     # Handles Posts, Likes, Comments, and User Feeds
│   ├── job-service/      # Job postings, applications, and search
│   ├── messaging-service/# Real-time chatting powered by WebSockets
│   ├── network-service/  # Connection requests, recommendations, and followers
│   └── profile-service/  # User profiles, experiences, education, and skills
└── linkedin-frontend/    # Next.js frontend web app
```

---

## 🚦 Getting Started & Local Setup

### **Prerequisites**
Make sure you have the following installed on your machine:
* **Java 17 Development Kit (JDK)**
* **Maven 3.8+**
* **Node.js (v18 or higher)** & **npm**
* **MySQL Server** (running locally on port 3306 or configured environment variables)

---

### **Database Preparation**
Each microservice has its own dedicated MySQL database. Create the following databases in your MySQL instance before starting:
```sql
CREATE DATABASE linkedin_auth;
CREATE DATABASE linkedin_profile;
CREATE DATABASE linkedin_network;
CREATE DATABASE linkedin_feed;
CREATE DATABASE linkedin_messaging;
CREATE DATABASE linkedin_job;
```
*(Flyway will automatically execute migrations and create tables when the services boot up)*

---

### **1. Building the Backend**
From the root folder, run a clean Maven build:
```bash
mvn clean install -DskipTests
```

---

### **2. Launching Services (Startup Sequence)**
To run the project locally, services **must** be started in the following order:

| Order | Service | Port | Folder | Command |
| :--- | :--- | :--- | :--- | :--- |
| **1** | Centralized Config Server | `8888` | `/config-server` | `mvn spring-boot:run` |
| **2** | Eureka Service Discovery | `8761` | `/service-discovery` | `mvn spring-boot:run` |
| **3** | Core Microservices | *Various*| `/services/<service>` | `mvn spring-boot:run` (run each service) |
| **4** | API Gateway Router | `8080` | `/api-gateway` | `mvn spring-boot:run` |
| **5** | Frontend App | `3000` | `/linkedin-frontend`| `npm run dev` |

---

## ✨ Features Implemented

1. **Authentication & Authorization**: Secure registration, JWT token generation, routing filters, and auth state persistence.
2. **Professional Profile**: Experience builder, education history, profile summary, skills section, and customization options.
3. **Professional Network**: Connect with other users, accept/decline connection requests, and view network statistics.
4. **Interactive Feed**: Create posts, upload media support, write comments, and like/react to posts.
5. **Real-time Messaging**: Instantly chat with active connections via custom WebSocket rooms and STOMP messaging.
6. **Job Portal**: Search jobs by title/location, view salaries, post new job listings, and apply with dynamic status tracking.

---

## 🔒 Security & Gateway Features
* **Stateless Authentication**: JWT tokens are verified at the **API Gateway** before request redirection, protecting microservices from unauthorized requests.
* **CORS Management**: Centralized CORS filter implemented at the Gateway level to allow clean communication with the Next.js frontend.
