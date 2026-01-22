# Hybrid Enterprise Incident Manager

A full-stack incident management system with automated triage, SLA escalation, and email notifications using Spring Boot and n8n.

## 🚀 Features
- Create incidents with severity levels
- AI-powered incident summarization
- SLA-based escalation
- Escalation email notifications
- Resolution email notifications
- Full audit logging
- REST API for incident lifecycle
- Webhook-based automation workflows

## 🛠 Tech Stack
- Backend: Spring Boot (Java)
- Database: MySQL
- Automation: n8n
- Notifications: Gmail
- Scheduler: Spring @Scheduled

## 📂 Project Structure
incident-manager/
├── src/
├── pom.xml
├── README.md
├── .gitignore
├── db-schema.sql
├── n8n-workflows/
│   ├── incident-automation.json
│   ├── incident-escalation.json
│   └── incident-resolved.json

## ⚙️ Setup Instructions

### 1. Clone Repo
git clone https://github.com/Siddhi405/incident-manager.git  
cd incident-manager

### 2. Setup Database
CREATE DATABASE incident_manager;  
USE incident_manager;  
SOURCE db-schema.sql;

### 3. Configure Environment
Create .env file:  
DB_USERNAME=root  
DB_PASSWORD=yourpassword

### 4. Start Spring Boot
mvn spring-boot:run

### 5. Start n8n
n8n

### 6. Import n8n Workflows
Open http://localhost:5678  
Import JSON files from n8n-workflows

## 🔁 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
POST | /incident | Create incident |
GET | /incident | List incidents |
PUT | /incident/{id} | Update incident |
PUT | /incident/{id}/resolve | Resolve incident |
GET | /incident/{id}/logs | View audit logs |
DELETE | /incident/all | Delete all incidents |

## 📧 Automation Flow

1. Create incident → summary generated
2. SLA timer starts
3. SLA breach → Escalation email sent
4. Resolve incident → Resolution email sent

