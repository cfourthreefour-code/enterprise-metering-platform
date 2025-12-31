# Enterprise Consumption Metering Platform

A production-ready, multi-tenant consumption metering and billing platform that tracks usage of any pay-per-use service (APIs, cloud resources, compute hours, etc.) and generates accurate invoices. This platform models SAP's consumption-based pricing strategy for SAP BTP and SAP Analytics Cloud.

## 🎯 Features

- **Multi-Tenant Architecture**: Complete data isolation with tenant_id on every query
- **Flexible Metering**: Track any unit of consumption (API calls, tokens, GB, compute hours, etc.)
- **Tiered Pricing**: Automatic cost calculation based on tenant tiers (Starter, Professional, Enterprise)
- **Usage Quotas**: Enforce monthly/daily limits with warning thresholds to prevent overuse
- **Real-Time Analytics**: Dashboard-ready metrics and invoice generation
- **Billing Cycles**: Automated invoice aggregation and billing cycle management
- **RESTful API**: Comprehensive REST API with OpenAPI/Swagger documentation

## 🛠 Tech Stack

- **Java**: 21
- **Spring Boot**: 3.5.8
- **Database**: PostgreSQL (production), H2 (testing)
- **Build Tool**: Maven
- **ORM**: JPA/Hibernate
- **API Documentation**: SpringDoc OpenAPI 3 (Swagger UI)
- **Validation**: Jakarta Bean Validation

## 📋 Prerequisites

- Java 21 or higher
- Maven 3.8+ 
- PostgreSQL 12+ (for local development)
- Git

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone <repository-url>
cd metering-platform
```

### 2. Database Setup

Create a PostgreSQL database:

```sql
CREATE DATABASE metering_db;
```

Or using psql:

```bash
psql -U postgres -c "CREATE DATABASE metering_db;"
```

### 3. Configuration

The application uses environment variables for configuration. Set the following environment variables or modify `src/main/resources/application.yml`:

```bash
# Database Configuration
export DB_URL=jdbc:postgresql://localhost:5432/metering_db
export DB_USERNAME=postgres
export DB_PASSWORD=your_password

# Optional: Server Configuration
export SERVER_PORT=8080
export SPRING_PROFILES_ACTIVE=dev
```

For development, you can also use the default values in `application.yml` which connect to:
- Host: `localhost`
- Port: `5432`
- Database: `metering_db`
- Username: `postgres`
- Password: `postgres`

### 4. Build the Project

```bash
mvn clean install
```

### 5. Run the Application

**Option 1: Using Maven**

```bash
mvn spring-boot:run
```

**Option 2: Using JAR**

```bash
java -jar target/metering-platform-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080` (or the port specified in configuration).

### 6. Verify Installation

Check the health endpoint:

```bash
curl http://localhost:8080/api/v1/health
```

Or visit: http://localhost:8080/api/v1/health

You should see:

```json
{
  "status": "UP",
  "timestamp": "2024-01-15T10:30:00Z",
  "application": "metering-platform",
  "version": "1.0.0"
}
```

## 📚 API Documentation

Once the application is running, access the interactive API documentation:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

## 🔧 Configuration Options

The application supports multiple configuration options via environment variables or `application.yml`. See `application.yml` for detailed comments on each setting.

### Key Configuration Sections:

- **Server**: Port, context path
- **Database**: Connection URL, credentials, connection pooling (HikariCP)
- **JPA/Hibernate**: DDL mode, SQL logging, dialect
- **Logging**: Log levels, file output, patterns
- **OpenAPI**: Swagger UI configuration

### Profiles

The application supports multiple Spring profiles:

- **dev**: Development profile (default)
- **prod**: Production profile
- **test**: Test profile (automatically used during tests)

Set the profile using:

```bash
export SPRING_PROFILES_ACTIVE=prod
```

Or in `application.yml`:

```yaml
spring:
  profiles:
    active: prod
```

## 🧪 Testing

### Run All Tests

```bash
mvn clean test
```

### Run Tests with Coverage

```bash
mvn clean test jacoco:report
```

### Test Configuration

Tests use H2 in-memory database automatically. Configuration is in `src/test/resources/application-test.properties`.

**Test Statistics**:
- Unit tests for services and repositories
- Integration tests for controllers
- Repository tests with JPA slice tests

## 📡 API Endpoints Summary

### Health
- `GET /api/v1/health` - Health check

### Tenants
- `POST /api/v1/tenants` - Create tenant
- `GET /api/v1/tenants/{tenantId}` - Get tenant
- `PUT /api/v1/tenants/{tenantId}` - Update tenant
- `DELETE /api/v1/tenants/{tenantId}` - Delete tenant
- `GET /api/v1/tenants` - List all tenants (paginated)
- `GET /api/v1/tenants/status/{status}` - Get tenants by status
- `GET /api/v1/tenants/tier/{tier}` - Get tenants by tier
- `GET /api/v1/tenants/search?name={name}` - Search tenants by name

### Metering
- `POST /api/v1/meter` - Record usage event
- `GET /api/v1/meter/usage/{tenantId}` - Get usage history
- `GET /api/v1/meter/usage/{tenantId}/paginated` - Get paginated usage history
- `GET /api/v1/meter/usage/{tenantId}/service/{serviceName}` - Get usage by service

### Analytics
- `GET /api/v1/analytics/invoice/{tenantId}` - Generate invoice for tenant
- `GET /api/v1/analytics/invoices` - Generate invoices for all tenants
- `GET /api/v1/analytics/metrics` - Get system-wide metrics
- `GET /api/v1/analytics/breakdown/{tenantId}` - Get usage breakdown by service

### Quota Limits
- `POST /api/v1/quota-limits` - Create quota limit
- `GET /api/v1/quota-limits/{tenantId}/{serviceName}` - Get quota limit
- `PUT /api/v1/quota-limits/{tenantId}/{serviceName}` - Update quota limit
- `DELETE /api/v1/quota-limits/{tenantId}/{serviceName}` - Delete quota limit
- `GET /api/v1/quota-limits/tenant/{tenantId}` - Get all quota limits for tenant
- `GET /api/v1/quota-limits/tenant/{tenantId}/active` - Get active quota limits

### Billing Cycles
- `POST /api/v1/billing-cycles` - Create billing cycle
- `GET /api/v1/billing-cycles/{cycleId}` - Get billing cycle
- `PUT /api/v1/billing-cycles/{cycleId}` - Update billing cycle
- `DELETE /api/v1/billing-cycles/{cycleId}` - Delete billing cycle
- `GET /api/v1/billing-cycles/tenant/{tenantId}` - Get billing cycles for tenant
- `GET /api/v1/billing-cycles/tenant/{tenantId}/period` - Get billing cycle by period
- `POST /api/v1/billing-cycles/generate/{tenantId}` - Generate billing cycle from usage

For detailed API documentation with request/response examples, see [API_REFERENCE.md](API_REFERENCE.md) or visit the Swagger UI.

## 🏗 Project Structure

```
metering-platform/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/meteringplatform1/
│   │   │       ├── meteringplatform/
│   │   │       │   ├── controller/      # REST controllers
│   │   │       │   ├── service/         # Business logic
│   │   │       │   ├── repository/      # Data access layer
│   │   │       │   ├── entity/          # JPA entities
│   │   │       │   ├── dto/             # Data transfer objects
│   │   │       │   ├── exception/       # Exception handling
│   │   │       │   └── config/          # Configuration classes
│   │   │       └── metering_platform/
│   │   │           └── MeteringPlatformApplication.java
│   │   └── resources/
│   │       ├── application.yml          # Main configuration
│   │       ├── application-dev.yml      # Dev profile config
│   │       ├── application-prod.yml     # Prod profile config
│   │       └── schema.sql               # Database schema
│   └── test/
│       ├── java/                        # Test classes
│       └── resources/
│           └── application-test.properties  # Test configuration
├── pom.xml                              # Maven configuration
├── README.md                            # This file
└── API_REFERENCE.md                     # Detailed API documentation
```

## 💡 Usage Example

### 1. Create a Tenant

```bash
curl -X POST http://localhost:8080/api/v1/tenants \
  -H "Content-Type: application/json" \
  -d '{
    "tenantId": "acme-corp",
    "tenantName": "ACME Corporation",
    "tier": "enterprise",
    "status": "active",
    "contactEmail": "billing@acme.com"
  }'
```

### 2. Create a Quota Limit

```bash
curl -X POST http://localhost:8080/api/v1/quota-limits \
  -H "Content-Type: application/json" \
  -d '{
    "tenantId": "acme-corp",
    "serviceName": "api",
    "monthlyLimit": 1000000,
    "warningThreshold": 800000,
    "isActive": true
  }'
```

### 3. Record Usage

```bash
curl -X POST http://localhost:8080/api/v1/meter \
  -H "Content-Type: application/json" \
  -d '{
    "tenantId": "acme-corp",
    "serviceName": "api",
    "unitsConsumed": 150,
    "operation": "data_analysis",
    "userId": "user123"
  }'
```

### 4. Generate Invoice

```bash
curl "http://localhost:8080/api/v1/analytics/invoice/acme-corp?start=2024-01-01&end=2024-01-31"
```

## 🔒 Security Notes

⚠️ **Important**: This is a reference implementation. For production use, you should add:

- Authentication and Authorization (e.g., JWT, OAuth2)
- HTTPS/TLS encryption
- Rate limiting
- Input validation and sanitization
- Audit logging
- API key management

## 📝 License

This project is created as a portfolio demonstration for SAP internship applications.

## 🤝 Contributing

This is a portfolio project. For questions or feedback, please reach out via the repository.

## 📞 Support

For issues or questions:
1. Check the [API_REFERENCE.md](API_REFERENCE.md) for API details
2. Review the Swagger UI at http://localhost:8080/swagger-ui.html
3. Check application logs in `logs/metering-platform.log`

---

**Built for SAP STAR Program** - Demonstrating enterprise SaaS billing patterns and multi-tenant architecture.
