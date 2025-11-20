
# 🚀 **Automation Service – Smart Task Automation System**

The **Automation Service** is the core engine of the Smart Task Automation System.
It periodically evaluates automation rules, checks task conditions, and performs actions such as:

* Sending reminder notifications
* Updating task status
* Triggering follow-up actions

This service uses **Entity + Repository** to store automation logs and ensure **idempotency** (prevent duplicate alerts).

---

# 🧩 **Key Responsibilities**

* Fetch enabled rules from Rule Service
* Fetch tasks from Task Service
* Evaluate rule conditions
* Perform actions (notifications, status updates)
* Prevent duplicate executions using Automation Logs
* Run on a fixed scheduler interval
* Allow manual execution

---

# 🛠️ **Tech Stack**

* Java 21
* Spring Boot 3.x
* Spring Web
* Spring Data JPA
* Lombok
* MySQL
* RestTemplate (inter-service communication)
* Spring Scheduler

---

# 📂 **Project Structure**

```
automation-service/
 ├── controller/
 ├── scheduler/
 ├── service/
 ├── dto/
 ├── entity/
 ├── repository/
 ├── exception/
 └── AutomationServiceApplication.java
```

---

# ⚙️ **Configuration (application.properties)**

```properties
server.port=8084
spring.application.name=automation-service

# Task Service
task.service.url=http://localhost:8081

# Rule Service
rule.service.url=http://localhost:8082

# Notification Service
notification.service.url=http://localhost:8083

# Scheduler interval: 1 minute
automation.interval.ms=60000

# Database (MySQL)
spring.datasource.url=jdbc:mysql://localhost:3306/automation_service?useSSL=false
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
```

---

# 🗄️ **Database Table (Automation Logs)**

The service maintains an **automation_logs** table to prevent executing the same rule on the same task more than once per day.

### Sample Table Structure

| Column        | Description         |
| ------------- | ------------------- |
| taskId        | ID of affected task |
| ruleId        | Rule applied        |
| action        | Performed action    |
| executionDate | Date (yyyy-MM-dd)   |
| executedAt    | Timestamp           |
| status        | SUCCESS / FAILED    |
| message       | Error/success info  |

✔ Unique constraint on `(taskId, ruleId, executionDate)` ensures idempotency.

---

# 🧠 **How Automation Works**

### **1. Scheduler triggers every X minutes**

Configured via:

```
automation.interval.ms
```

### **2. Fetch enabled rules**

```
GET http://localhost:8082/api/rules/enabled
```

### **3. Fetch all tasks**

```
GET http://localhost:8081/api/tasks
```

### **4. Check conditions**

Supported conditions:

* **PENDING_FOR_DAYS**: Task pending for N days
* **DUE_SOON**: Task due in N days

### **5. Idempotency check**

Prevents duplicate processing.

### **6. Execute action**

Supported actions:

* **SEND_REMINDER** → calls Notification Service
* **UPDATE_STATUS** → updates Task Service

---

# 🔗 **Inter-Service Communication**

### 📤 Notification Service API Call

```
POST http://localhost:8083/api/notifications/send
```

### 📝 Task Update API

```
PUT http://localhost:8081/api/tasks/{taskId}
```

---

# 🌐 **API Endpoints of Automation Service**

## ✅ **Manual Run**

```
GET /api/automation/run-once
```

Response:

```json
{
  "message": "Rules executed manually",
  "rules": 2
}
```

---

## 💚 **Health Check**

```
GET /api/automation/health
```

Response:

```json
{
  "status": "Automation Service is running"
}
```

---

# 🧪 **Postman Test Cases**

### 1️⃣ Manual Run

```
GET http://localhost:8084/api/automation/run-once
```

### 2️⃣ Health Check

```
GET http://localhost:8084/api/automation/health
```

### 3️⃣ End-to-End Test Flow

1. Create a task in Task Service
2. Create an enabled rule in Rule Service
3. Run manually
4. Check Notification Service logs / email
5. Check `automation_logs` table

---

# 📘 **Example Rule to Test**

```
{
  "name": "Due soon reminder",
  "conditionType": "DUE_SOON",
  "conditionValue": 2,
  "actionType": "SEND_REMINDER",
  "actionPayload": "Your task is due soon",
  "enabled": true
}
```

---

# 📈 **Why Entity + Repository?**

* Ensures a rule runs only once per day per task
* Prevents duplicate reminders
* Enables audit logs
* Helps debugging
* Makes microservice more **production-ready**
* Easy to explain in interviews

---

# 🏁 **Running the Service**

1. Start MySQL
2. Start Task Service
3. Start Rule Service
4. Start Notification Service
5. Run Automation Service:

```
mvn spring-boot:run
```

Service runs at:

```
http://localhost:8084
```

---

# 🎯 **Conclusion**

The Automation Service is the **brain** of your microservice system.
It brings together tasks, rules, and notifications in a reliable, scalable, and professional way.

It is the strongest project piece in your resume.

---
