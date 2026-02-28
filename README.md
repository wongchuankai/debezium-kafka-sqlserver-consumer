# A Java Kafka consumer that processes Debezium CDC (Change Data Capture) events and replicates them to SQL Server in real time.

A ready-to-use setup for running a Debezium SQL Server Change Data Capture (CDC) connector on Windows using Docker.

---

## Prerequisites

- **Docker & Docker Compose** — Make sure Docker is installed and running on your machine.
- **SQL Server** — A running SQL Server instance with CDC enabled (or ready to be enabled).
- **Git** — To clone this repository.

---

## What's Inside

| File / Resource | Description |
|---|---|
| `docker-compose.yml` | Spins up Zookeeper, Kafka, Kafka Connect (Debezium), and Kafka UI |
| SQL Scripts | Scripts to enable and verify CDC on your database and tables |
| README | You're reading it |

---

## Configuring SQL Server for CDC

### 1. Enable CDC on the Database

Run this in SQL Server Management Studio (SSMS):

```sql
EXEC sys.sp_cdc_enable_db;
```

### 2. Enable CDC on a Table

Replace `Employee` with your target table name:

```sql
EXEC sys.sp_cdc_enable_table
    @source_schema = 'dbo',
    @source_name   = 'Employee',
    @role_name     = NULL;
```

### 3. Verify CDC is Active

Check the database:

```sql
SELECT name, is_cdc_enabled
FROM sys.databases
WHERE name = 'YourDatabaseName';
```

Check the table:

```sql
SELECT * FROM cdc.change_tables;
```

---

## Running the Stack

### Start Services

```bash
git clone <repository-url>
cd <repository-folder>
docker-compose up -d
```

### Access the Services

| Service | URL |
|---|---|
| Kafka UI | http://localhost:8080 |
| Kafka Connect REST API | http://localhost:8083 |

### Stop Services

```bash
docker-compose down
```

---

## Docker Services Overview

| Service | Image | Port | Purpose |
|---|---|---|---|
| Zookeeper | `confluentinc/cp-zookeeper:7.2.2` | 2181 | Manages Kafka cluster metadata |
| Kafka | `confluentinc/cp-kafka:7.2.2` | 9092 | Message broker |
| Kafka Connect | `debezium/connect:1.9` | 8083 | Runs Debezium connectors |
| Kafka UI | `provectuslabs/kafka-ui:latest` | 8080 | Web UI for Kafka management |

The `docker-compose.yml` comes pre-configured for Debezium. Adjust environment variables as needed for your setup.

---

## Additional Notes

### SQL Server Agent Must Be Running

CDC requires SQL Server Agent to be active. Verify its status in SSMS under **Object Explorer → SQL Server Agent**, or run:

```sql
EXEC master.dbo.xp_servicecontrol 'QUERYSTATE', 'SQLSERVERAGENT';
```

### Test with Sample Data

Once CDC is enabled, insert a test record to confirm events are captured:

```sql
INSERT INTO [User] (Id, Username, Email, DateOfBirth)
VALUES (1, 'JohnDoe', 'johndoe@example.com', '1990-01-15');
```

---

## Contributing

Contributions are welcome — fork the repo and open a pull request with your improvements or additional configurations.
