# Issue Tracking System

## Candidate Information
- **Name:** Gautam Daga
- **Email:** gaudaga@deloitte.com
- **Assessment Batch:** Spring Boot Week 3

## Project Overview
This application is a microservices-based Issue Tracking System for managing users, projects, and issues.

It solves the problem of tracking project work in a structured way by separating responsibilities into three services:
- **User Service** for user management and login
- **Project Service** for project CRUD and ownership
- **Issue Service** for issue CRUD and assignment
 
Requests flow through the **API Gateway** and are routed using **Eureka** service discovery.

Key features:
- User signup and login with JWT
- API Gateway routing with Eureka discovery
- BCrypt password hashing with legacy plaintext migration support
- Project creation, update, delete, and retrieval
- Issue creation, update, and retrieval
- Inter-service communication using Feign and RestTemplate
- Swagger documentation for testing
- Structured JSON error responses for 401 / 404 / 503 / 400 scenarios

## Technology Stack
- **Backend:** Spring Boot
- **Microservices:** Spring Cloud, Eureka, API Gateway
- **Database:** MySQL
- **API Documentation:** Swagger / SpringDoc OpenAPI
- **Inter-service communication:** Feign Client, RestTemplate
- **Authentication:** JWT + BCrypt

## Service Endpoints

### User Service
- `POST /api/users`
- `POST /api/users/login`
- `GET /api/users`
- `GET /api/users/{userId}`
- `GET /api/users/{userId}/issues`
- `GET /api/users/username/{username}/issues`

### Project Service
- `POST /api/projects`
- `GET /api/projects`
- `GET /api/projects/{projectId}`
- `PUT /api/projects/{projectId}`
- `DELETE /api/projects/{projectId}`
- `GET /api/projects/{projectId}/issues`
- `GET /api/projects/projectName/{projectName}/issues`
- `GET /api/projects/owner/{ownerId}`

### Issue Service
- `POST /api/issues`
- `GET /api/issues`
- `GET /api/issues/{id}`
- `PUT /api/issues/{id}`
- `GET /api/issues/project/{projectId}`
- `GET /api/issues/owner/{ownerId}`
- `GET /api/issues/assignee/{assigneeId}`

## Error Handling Summary

- **401 Unauthorized**: missing/invalid JWT, expired JWT, or missing claims at gateway
- **404 Not Found**: unknown gateway route or unknown service endpoint
- **503 Service Unavailable**: service discovery unavailable or target service instance cannot be reached
- **400 Bad Request**: validation failures, invalid path variables, duplicate data, or business-rule violations

## Setup Instructions
1. Clone the repository.
2. Start MySQL and create the required databases:
   - `users_its`
   - `project_its`
   - `issue_its`
3. Start the Eureka server.
4. Start the API Gateway.
5. Start `user-service`.
6. Start `project-service`.
7. Start `issue-service`.
8. Use Swagger UI or the API Gateway endpoints to test the application.
9. For browser-based frontend testing, use `http://localhost:4200` as the allowed origin in the gateway CORS config.

## Assumptions
- JWT is used for authentication.
- Passwords are stored using BCrypt hashing in `user-service`.
- Existing legacy plaintext passwords are migrated to BCrypt on successful login.
- `projectOwnerId` and `assigneeId` are stored as IDs across services instead of direct JPA relations.
- `GET /api/projects/owner/{ownerId}` uses RestTemplate to fetch user details from `user-service`.
- Gateway is the trusted source for identity headers forwarded to downstream services.
- Logout is currently client-side only unless token revocation is added later.

## Known Limitations
- Issue comments are not implemented as a separate feature.
- Some inter-service endpoints use simplified demo-style DTOs.
- The current logout flow is stateless; immediate token revocation is not yet implemented.
- Stronger resilience patterns (retry/circuit breaker/saga) are not yet added for cross-service operations.