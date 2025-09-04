# CHEF Backend

This project is the **CHEF Backend** application built with Spring Boot 3.1.1 and Java 17.
It uses environment variables to configure database, email, SMS gateway, and payment gateway integrations.

---

## 📋 Prerequisites

Before running the application, make sure you have:

- A running database
- Valid credentials for:
  - Database
  - Email server
  - SMS gateways (Clickatell, InfoBip, ZB)
  - ZB Wallet Payment Gateway

---

## ⚙️ Environment Setup

The application relies on an `api.env` file for configuration.

1. Create a file named **`api.env`** in the root directory of the project.
2. Copy the following content into it and fill in the missing values:

```env
# Database Credentials
SPRING_DATASOURCE_URL=
SPRING_DATASOURCE_USERNAME=
SPRING_DATASOURCE_PASSWORD=
# SPRING_DATASOURCE_DIALECT=org.hibernate.dialect.MariaDB103Dialect
# SPRING_DATASOURCE_DIALECT=org.hibernate.dialect.MySQL8Dialect

SERVER_PORT=8405
JWT_SECRET=

CLIENT_PORTAL_URL=https://maas.yala.co.zw

# Email Configurations
EMAIL_HOST=
EMAIL_PORT=
EMAIL_USERNAME=
EMAIL_PASSWORD=
EMAIL_SIGNATURE=https://my.jugaad.co.zw

# SMS Gateway Passwords
DEFAULT_SMS_GATEWAY=ZB

CLICKATELL_API_KEY=
CLICKATELL_API_URL=https://platform.clickatell.com/messages/http/send

ZB_API_URL=http://10.432.395.322:2000

INFO_BIP_API_URL=https://69v36d.api.infobip.com
INFO_BIP_API_KEY=App e92
INFO_BIP_SENDER=InfoSMS

# ZB Payment Gateway credentials
ZB_WALLET_URL=https://zbnet.zb.co.zw/wallet_sandbox_api
ZB_WALLET_RESULT_URL=https://api.maas.jugaad.co.zw/api/v1/payments/webhook
ZB_WALLET_RETURN_URL=https://maas.jugaad.co.zw
ZB_WALLET_DEFAULT_PAYMENT_API_KEY=
ZB_WALLET_DEFAULT_API_SECRET=
ZB_WALLET_WALLET_ACCOUNT_REG_API_KEY=

# Scheduled Jobs
MEMBER_BILLING_JOB=0 30 0 * * *
SME_BILLING_JOB=0 30 1 * * *
BILLING_CYCLE_RESET_JOB=0 0 0 * * *

```

---

## 🐳 Docker Compose Setup

To run the backend with Docker, follow these steps:

1. **Ensure Docker & Docker Compose are installed**  
   - [Install Docker](https://docs.docker.com/get-docker/)  
   - [Install Docker Compose](https://docs.docker.com/compose/install/)

2. **Create a Docker Compose file**  
   In the root directory of the project, create a file named **`docker-compose.yml`**.

3. **Paste the following configuration into `docker-compose.yml`:**

```yaml
version: "3.8"

services:
  maas-backend:
    image: cap10/myrepository:maas-backend
    container_name: maas-backend
    env_file:
      - ./api.env
    ports:
      - 8765:8765
    labels:
      - traefik.frontend.rule=Host:api.maas.jugaad.co.zw
      - traefik.port=8405
      - traefik.enable=true
    restart: unless-stopped
    networks:
      net:
        ipv4_address: "192.168.1.196"
    volumes:
      - /home/deployment/upload-dir:/opt/upload-dir

networks:
  net:
    driver: bridge
    ipam:
      config:
        - subnet: 192.168.1.0/24
```

4. **Build the project**

```cmd
mvn clean install -DskipTests
```
5. Build docker image

```cmd
docker compose build
```

6. Running the Application
```
docker compose up -d maas-backend
```

