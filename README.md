# StudentPortal

## Description
Application web pour la gestion des étudiants, avec un backend Spring Boot et un frontend statique.

## Structure du projet
- `backend/` : Application Spring Boot
- `frontend/` : Frontend HTML
- `student-portal-k8s/` : Fichiers Kubernetes
- `docker-compose.yml` : Déploiement local via Docker Compose

## Prérequis
- Docker & Docker Compose
- Java 21
- Maven 3.9.9
- Kubernetes (optionnel pour déploiement prod)

## Commandes
### Build backend
```bash
cd backend
mvn clean package
