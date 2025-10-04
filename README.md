# Spring Boot + Kafka + React Dashboard

## Prerequisites
- Docker & Docker Compose
- Java 21 + Maven
- Node.js 18+ & npm

## Local Setup (Kafka KRaft mode - Apache Kafka)

### Start Kafka
```bash
docker compose up -d

```
### 2. Run Spring Boot backend
```bash
./mvnw spring-boot:run
```

Backend runs at http://localhost:8080

### 3. Run React frontend
```bash
cd ui
npm install
npm start
```

Frontend runs at http://localhost:3000

---
Features:
- Create & list topics
- Create & list consumer groups


---
## API Testing with curl
### Create Topic
```bash
curl -X POST "http://localhost:8080/api/topics?name=test-topic&partitions=1&replication=1"
```

### Create Consumer Group
```bash
curl -X POST "http://localhost:8080/api/consumers?groupId=test-group"
```

### List Topics
```bash
curl http://localhost:8080/api/topics
```

### List Consumer Groups
```bash
curl http://localhost:8080/api/consumers
```

## Combined Build (React + Spring Boot)
1. Go to `/ui` and run `npm run build`.
2. Copy the contents of `/ui/build` into `src/main/resources/static/`.
   ```bash
   cp -r ui/build/* src/main/resources/static/
   ```
3. Rebuild the Spring Boot app: `./mvnw clean package`.
4. Start the app: `java -jar target/spring-boot-kafka-local-0.0.1-SNAPSHOT.jar`.
5. Access the combined app at: [http://localhost:8080](http://localhost:8080).
