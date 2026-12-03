# Sistema de Solicitudes Administrativas – IES Lima 2026

Sistema web para registrar, atender y dar seguimiento a las solicitudes administrativas de los estudiantes de un Instituto de Educación Superior.
Proyecto final del curso **Marcos de Desarrollo Web** – Universidad Tecnológica del Perú.

## Tecnologías
- Java 17 · Spring Boot 3.5.6
- Spring MVC · Thymeleaf · Bootstrap 5
- Spring Data JPA (Hibernate) · Bean Validation
- Spring Security (login por rol, BCrypt, CSRF)
- MySQL

## Funcionalidades
- Inicio de sesión con tres roles: **Administrador**, **Personal administrativo** y **Estudiante**.
- Administrador: panel de indicadores, CRUD de usuarios y de tipos de solicitud.
- Estudiante: registra solicitudes (código automático `SOL-AAAA-NNNN`) y ve su línea de tiempo.
- Personal: bandeja por área, cambio de estado, derivación y observaciones.
- Historial de cada cambio de estado (trazabilidad).



## Estructura
```
src/main/java/...
├── modelo            entidades JPA
├── interfaces        repositorios
├── interfaceService  contratos de servicio
├── service           reglas de negocio
├── controlador       controladores MVC
├── config            Spring Security
├── filtro            registro de peticiones
└── excepcion         errores de negocio
```

## Autor
Edwin Valencia Anca
