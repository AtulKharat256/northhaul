# NorthHaul Testing Report

| Field | Detail |
|-------|--------|
| **Version** | 1.1 |
| **Date** | 26-Apr-2026 |
| **Author** | Atul |
| **Project** | NorthHaul Freight Logistics Management System |

---

## 1. Introduction
This report documents the testing activities performed on the NorthHaul Freight Logistics Management System. Testing was performed in two phases:
1. **Unit Testing** — Automated tests written using JUnit 5 + Mockito, run via Maven.
2. **Manual Functional Testing** — End-to-end testing of the application running locally on `http://localhost:8080`.

---

## 2. Test Environment

| Property | Value |
|----------|-------|
| **OS** | Windows 11 |
| **JDK Version** | Java 25 (Oracle HotSpot JVM) |
| **Backend** | Spring Boot 3.4.1 |
| **Database** | MySQL 8 |
| **Unit Test Framework** | JUnit 5 + Mockito 5 (`spring-boot-starter-test`) |
| **Test Runner** | Maven Surefire Plugin 3.5.2 |
| **Manual Testing Browser** | Google Chrome / Microsoft Edge |
| **API Exploration** | Swagger UI (`http://localhost:8080/swagger-ui.html`) |

---

## 3. Unit Testing

### 3.1 Tool & Setup
- **Framework**: JUnit 5 (via `spring-boot-starter-test`, no extra dependencies needed)
- **Mocking**: Mockito 5 with `@ExtendWith(MockitoExtension.class)`
- **Assertions**: AssertJ (bundled with `spring-boot-starter-test`)
- **Mockito Config**: `src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker` set to `mock-maker-subclass` for Java 25 compatibility
- **Run Command**: `mvn test` from the `software/northhaul/` directory

### 3.2 Test Files Created

| File | Location | Tests |
|------|----------|-------|
| `ShipmentServiceTest.java` | `src/test/java/com/northhaul/service/` | 8 |
| `DispatchServiceTest.java` | `src/test/java/com/northhaul/service/` | 7 |
| `FleetServiceTest.java` | `src/test/java/com/northhaul/service/` | 5 |

### 3.3 Unit Test Cases

#### ShipmentService Tests

| Test ID | Test Method | Description | Result |
|---------|-------------|-------------|--------|
| TC-U01 | `createShipment_withNoClient_shouldReturnResponse` | Create shipment without a client, expect valid response | ✅ PASS |
| TC-U02 | `createShipment_withDeliveryLocation_shouldAddStop` | Create shipment with a delivery location, expect a `DeliveryStop` added | ✅ PASS |
| TC-U03 | `createShipment_withInvalidClientId_shouldThrow` | Invalid `clientId` must throw `RuntimeException("Client not found")` | ✅ PASS |
| TC-U04 | `getAllShipments_shouldReturnList` | Repository with 2 records returns list of 2 responses | ✅ PASS |
| TC-U05 | `getAllShipments_emptyDatabase_returnsEmpty` | Empty repository returns empty list (no NPE) | ✅ PASS |
| TC-U06 | `getShipmentById_found_returnsShipment` | Existing ID returns correct shipment data | ✅ PASS |
| TC-U07 | `getShipmentById_notFound_throwsException` | Non-existent ID throws `EntityNotFoundException` | ✅ PASS |
| TC-U08 | `createShipment_referenceNoFormatIsCorrect` | Auto-generated reference number matches `NH-YYYYMMDD-XXXX` format | ✅ PASS |

#### DispatchService Tests

| Test ID | Test Method | Description | Result |
|---------|-------------|-------------|--------|
| TC-U09 | `getAvailableDrivers_returnsOnlyAvailableDrivers` | Only `AVAILABLE` status drivers are returned | ✅ PASS |
| TC-U10 | `getAvailableTrucks_returnsOnlyAvailableTrucks` | Only `AVAILABLE` status trucks are returned | ✅ PASS |
| TC-U11 | `assignDriverAndTruck_success_updatesStatuses` | Assignment sets driver → `ON_TRIP`, truck → `IN_USE`, shipment → `ASSIGNED` | ✅ PASS |
| TC-U12 | `assignDriverAndTruck_shipmentNotFound_throwsException` | Invalid shipment ID throws `RuntimeException("Shipment not found")` | ✅ PASS |
| TC-U13 | `assignDriverAndTruck_driverNotFound_throwsException` | Invalid driver ID throws `RuntimeException("Driver not found")` | ✅ PASS |
| TC-U14 | `assignDriverAndTruck_truckNotFound_throwsException` | Invalid truck ID throws `RuntimeException("Truck not found")` | ✅ PASS |
| TC-U15 | `assignDriverAndTruck_reassignment_freesOldDriverAndTruck` | Re-assigning to a new driver/truck frees old driver → `AVAILABLE`, old truck → `AVAILABLE` | ✅ PASS |

#### FleetService Tests

| Test ID | Test Method | Description | Result |
|---------|-------------|-------------|--------|
| TC-U16 | `addTruck_success_savesWithAvailableStatus` | New truck is saved with `AVAILABLE` status by default | ✅ PASS |
| TC-U17 | `addTruck_correctFields_arePersistedProperly` | Truck type and capacity are persisted correctly | ✅ PASS |
| TC-U18 | `addDriver_success_createsUserAndDriver` | Adding a driver creates both a `User` account and a `Driver` profile | ✅ PASS |
| TC-U19 | `addDriver_duplicateEmail_throwsException` | Duplicate email throws `IllegalArgumentException("Email is already registered")` | ✅ PASS |
| TC-U20 | `addDriver_passwordIsEncoded_beforeSave` | Driver's password is hashed using BCrypt before being saved to the database | ✅ PASS |

### 3.4 Unit Test Execution Summary

```
[INFO] Tests run: 20, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
[INFO] Total time: 2.739 s
```

| Metric | Count |
|--------|-------|
| **Total Tests** | 20 |
| **Passed** | 20 ✅ |
| **Failed** | 0 |
| **Skipped** | 0 |

---

## 4. Manual Functional Testing

### 4.1 Authentication & Security
| Test ID | Description | Expected Result | Actual Result | Status |
|---------|-------------|-----------------|---------------|--------|
| TC-M01 | Login with valid Manager credentials | Returns JWT token, redirects to Dashboard | As expected | ✅ PASS |
| TC-M02 | Login with valid Driver credentials | Returns JWT token, redirects to Driver UI | As expected | ✅ PASS |
| TC-M03 | Access API endpoint without JWT token | Returns `401 Unauthorized` | As expected | ✅ PASS |

### 4.2 Shipment Management
| Test ID | Description | Expected Result | Actual Result | Status |
|---------|-------------|-----------------|---------------|--------|
| TC-M04 | Create a new shipment via dashboard | Shipment saved and appears on dashboard table | As expected | ✅ PASS |
| TC-M05 | Dashboard data rendering on page load | Fetching `/api/shipments` populates the table correctly | As expected | ✅ PASS |
| TC-M06 | Dashboard modal interactions | Create shipment and assign modals open/close without UI conflicts | As expected | ✅ PASS |

### 4.3 Dispatch & Fleet
| Test ID | Description | Expected Result | Actual Result | Status |
|---------|-------------|-----------------|---------------|--------|
| TC-M07 | Fetch available drivers & trucks | Assignment modal shows only `AVAILABLE` drivers/trucks | As expected | ✅ PASS |
| TC-M08 | Assign Driver and Truck to a Shipment | Shipment → `ASSIGNED`, Driver → `ON_TRIP`, Truck → `IN_USE` | As expected | ✅ PASS |

### 4.4 Driver Application
| Test ID | Description | Expected Result | Actual Result | Status |
|---------|-------------|-----------------|---------------|--------|
| TC-M09 | Driver views assigned shipments | Driver UI shows only shipments assigned to their account | As expected | ✅ PASS |
| TC-M10 | Driver updates shipment status | Clicking "Pick Up" / "In Transit" updates status in database | As expected | ✅ PASS |
| TC-M11 | Upload Proof of Delivery (POD) | Image file saved to `./uploads/pod/` and linked to shipment | As expected | ✅ PASS |
| TC-M12 | Complete Delivery | Shipment → `DELIVERED`, Driver status auto-resets to `AVAILABLE` | As expected | ✅ PASS |

---

## 5. Overall Summary

| Testing Type | Total | Passed | Failed |
|--------------|-------|--------|--------|
| **Unit Tests (Automated)** | 20 | 20 ✅ | 0 |
| **Manual Functional Tests** | 12 | 12 ✅ | 0 |
| **Grand Total** | 32 | 32 ✅ | 0 |

---

## 6. Known Limitations & Future Work

- **Integration Tests**: Spring Boot `@SpringBootTest` integration tests with an in-memory H2 database are not yet implemented.
- **Controller Tests**: `@WebMvcTest` tests for REST API layer (request validation, HTTP status codes) not yet implemented.
- **Frontend Validation**: Some form fields in the HTML UI could have stricter client-side validation before API submission.

---

## 7. Conclusion

The NorthHaul system passes all **20 automated unit tests** and all **12 manual functional tests**, for a total of **32/32 tests passing**. The core business logic for shipment management, driver dispatch, fleet management, and proof-of-delivery is validated and functioning correctly. The system is stable for demonstration and initial Phase 1 rollout.
