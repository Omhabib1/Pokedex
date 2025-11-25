# Pokedex Search Engine

This project contains:
- Spring Boot backend (WebClient + Caffeine cache)
- React frontend (Vite) with proxy to backend
- Dockerfiles for backend and frontend

## Run backend locally
Requirements: Java 17+, Maven
```
cd backend
mvn -DskipTests package
java -jar target/pokedex-backend-0.0.1-SNAPSHOT.jar
```

## Run frontend locally
Requirements: Node 18+, npm
```
cd frontend
npm install
npm run dev
```


