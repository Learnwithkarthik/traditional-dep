# Cloudify Student Portal

A complete Spring Boot web application for demonstrating application deployment on a Google Cloud Compute Engine VM.

## Application features

- Public landing page
- Student registration
- Secure login and logout
- BCrypt password hashing
- Personal dashboard
- Create learning tasks
- Mark tasks complete or pending
- Delete tasks
- Persistent H2 file database
- Spring Boot health endpoint
- systemd deployment configuration
- Dockerfile for later Docker demonstrations

## Technology stack

- Java 17
- Spring Boot 3
- Spring Security
- Spring Data JPA
- Thymeleaf
- H2 file database
- Maven

## Run locally

Install Java 17 and Maven.

```bash
mvn clean package
java -jar target/student-portal.jar
```

Open:

```text
http://localhost:8080
```

Health endpoint:

```text
http://localhost:8080/actuator/health
```

## GCP VM requirements

Create a Compute Engine VM with:

- Operating system: Ubuntu 22.04 LTS or Ubuntu 24.04 LTS
- Machine type: e2-micro or e2-small
- Allow HTTP traffic: enabled
- External IPv4 address: enabled

The application listens on TCP port 8080. Create a VPC firewall rule allowing TCP 8080 for the VM.

Example firewall command:

```bash
gcloud compute firewall-rules create allow-student-portal-8080 \
  --network=default \
  --allow=tcp:8080 \
  --source-ranges=0.0.0.0/0 \
  --target-tags=student-portal
```

Add the network tag to the VM:

```text
student-portal
```

For a public production deployment, restrict source ranges where possible and place Nginx or a Google Cloud load balancer in front of the application.

## Manual deployment on GCP VM

### 1. Connect to the VM

Use the SSH button in the Google Cloud Console.

### 2. Install Git, Java and Maven

```bash
sudo apt-get update
sudo apt-get install -y git openjdk-17-jdk maven
java -version
mvn -version
```

### 3. Clone the repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
cd cloudify-student-portal
```

### 4. Build the application

```bash
mvn clean package
```

The generated JAR is:

```text
target/student-portal.jar
```

### 5. Test the application

```bash
java -jar target/student-portal.jar
```

Open:

```text
http://VM_EXTERNAL_IP:8080
```

Stop the foreground process with `Ctrl+C`.

## Run permanently using systemd

The repository includes an installation script.

```bash
chmod +x deploy/install-on-ubuntu.sh
./deploy/install-on-ubuntu.sh
```

Check service status:

```bash
sudo systemctl status student-portal
```

View application logs:

```bash
sudo journalctl -u student-portal -f
```

Restart:

```bash
sudo systemctl restart student-portal
```

Stop:

```bash
sudo systemctl stop student-portal
```

## Database persistence

The application stores data in:

```text
/opt/student-portal/data/
```

when installed through the systemd script.

This helps demonstrate persistent VM disk storage. Restarting the Java application does not remove registered users or tasks.

## Optional Docker demonstration

Build the JAR:

```bash
mvn clean package
```

Build the Docker image:

```bash
docker build -t cloudify-student-portal:v1 .
```

Run with a Docker volume:

```bash
docker volume create student-portal-data

docker run -d \
  --name student-portal \
  -p 8080:8080 \
  -v student-portal-data:/app/data \
  cloudify-student-portal:v1
```

Check:

```bash
docker ps
docker logs student-portal
```

Open:

```text
http://VM_EXTERNAL_IP:8080
```

The named volume preserves user and task data even if the container is removed and recreated.

## Classroom demo flow

1. Show the source code.
2. Build the JAR with Maven.
3. Run the JAR directly.
4. Register a student account.
5. Add learning tasks.
6. Restart the application and show that the data remains.
7. Run it as a systemd service.
8. Build a Docker image.
9. Run the container without a volume.
10. Run it again with a volume and demonstrate persistence.
11. Later place Nginx in front of it.
12. Later deploy multiple containers and demonstrate load balancing.

## Important production note

The included H2 database is suitable for demonstrations and small single-VM deployments. For a production system with multiple application instances, use Cloud SQL for MySQL or PostgreSQL.
