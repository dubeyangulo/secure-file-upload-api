# 🔐 Secure File Upload API

API REST desarrollada con **Spring Boot 3** que permite la gestión
segura de archivos, implementando controles de seguridad para prevenir
vulnerabilidades comunes en sistemas de subida y descarga de archivos.

Este proyecto está enfocado en **seguridad aplicada en backend**,
combinando autenticación, validación y manejo seguro de recursos.

------------------------------------------------------------------------

## 🏗️ Arquitectura

Cliente (curl / frontend) ↓ Spring Boot API ↓ Security Layer (JWT) ↓
File Storage Service ↓ PostgreSQL (metadatos) + File System (archivos
físicos)

![Arquitectura Secure File API](docs/secure_file_architecture.png)
------------------------------------------------------------------------

## 🚀 Tecnologías utilizadas

-   Java 17\
-   Spring Boot 3\
-   Spring Security\
-   JWT (Json Web Tokens)\
-   Spring Data JPA\
-   PostgreSQL\
-   Maven\
-   Docker

------------------------------------------------------------------------

## 🔐 Seguridad implementada

### ✔ Autenticación

-   JWT (stateless authentication)
-   Endpoints protegidos

### ✔ Validación de archivos

-   Tipos permitidos: pdf, png, jpg, jpeg
-   Validación de extensión
-   Validación de tamaño (máx 5MB)

### ✔ Prevención de ataques

-   Sanitización del nombre del archivo
-   Prevención de Path Traversal
-   Generación de nombre seguro (UUID)

### ✔ Control de acceso

-   Cada usuario solo puede ver, descargar y eliminar sus archivos

### ✔ Manejo seguro de errores

-   Respuestas controladas
-   No exposición de detalles internos

------------------------------------------------------------------------

## 📂 Estructura del proyecto

controller/ service/ repository/ entity/ dto/ security/ config/
exception/

------------------------------------------------------------------------

## 📌 Endpoints

### Públicos

POST /api/public/auth/register\
POST /api/public/auth/login

### Protegidos

POST /api/secure/files/upload\
GET /api/secure/files\
GET /api/secure/files/{id}/download\
DELETE /api/secure/files/{id}

------------------------------------------------------------------------

## 📦 Ejemplos

### Login

curl -X POST http://localhost:8082/api/public/auth/login\
-H "Content-Type: application/json"\
-d '{"username":"user","password":"123456"}'

### Upload

curl -X POST http://localhost:8082/api/secure/files/upload\
-H "Authorization: Bearer TU_TOKEN"\
-F file=@archivo.pdf

------------------------------------------------------------------------

## ▶️ Ejecución

docker compose up -d\
mvn spring-boot:run

Swagger: http://localhost:8082/swagger-ui.html

------------------------------------------------------------------------

## 👨‍💻 Autor

Dubey Angulo Sánchez
