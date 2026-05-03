# Hotel Booking API - Quick Start

---

## Running the API

### 1. Build

```bash
cd hotel-book
mvn clean compile
```

### 2. Start Server

```bash
java -cp "target\classes;C:\Users\USER\.m2\repository\org\xerial\sqlite-jdbc\3.41.2.1\sqlite-jdbc-3.41.2.1.jar" com.hotelbook.api.ApiGateway
```

Server runs on **http://localhost:8081**

---

## API Examples

### List Available Rooms

```bash
curl http://localhost:8081/rooms
```

### Create a Booking

```bash
curl -X POST http://localhost:8081/bookings \
  -H "Content-Type: application/json" \
  -d '{"roomId":1,"customerId":1,"paymentMethod":"credit_card"}'
```

### Get Booking Details

```bash
curl http://localhost:8081/bookings/1
```

---
