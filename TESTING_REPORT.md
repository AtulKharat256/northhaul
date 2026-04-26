# NorthHaul Testing Report

| Field | Detail |
|-------|--------|
| **Version** | 1.2 |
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
| **Containerization** | Docker Desktop (docker-compose) |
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
| `AdminServiceTest.java` | `src/test/java/com/northhaul/service/` | 4 |
| `AuditServiceTest.java` | `src/test/java/com/northhaul/service/` | 4 |
| `PodServiceTest.java` | `src/test/java/com/northhaul/service/` | 3 |
| `TrackingServiceTest.java` | `src/test/java/com/northhaul/service/` | 5 |
| `ReportServiceTest.java` | `src/test/java/com/northhaul/service/` | 5 |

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
| TC-D01 | `getAvailableDrivers_returnsOnlyAvailableDrivers` | Only `AVAILABLE` status drivers are returned | ✅ PASS |
| TC-D02 | `getAvailableTrucks_returnsOnlyAvailableTrucks` | Only `AVAILABLE` status trucks are returned | ✅ PASS |
| TC-D03 | `assignDriverAndTruck_success_updatesStatuses` | Assignment sets driver → `ON_TRIP`, truck → `IN_USE`, shipment → `ASSIGNED` | ✅ PASS |
| TC-D04 | `assignDriverAndTruck_shipmentNotFound_throwsException` | Invalid shipment ID throws `RuntimeException("Shipment not found")` | ✅ PASS |
| TC-D05 | `assignDriverAndTruck_driverNotFound_throwsException` | Invalid driver ID throws `RuntimeException("Driver not found")` | ✅ PASS |
| TC-D06 | `assignDriverAndTruck_truckNotFound_throwsException` | Invalid truck ID throws `RuntimeException("Truck not found")` | ✅ PASS |
| TC-D07 | `assignDriverAndTruck_reassignment_freesOldDriverAndTruck` | Re-assigning to a new driver/truck frees old driver and truck to `AVAILABLE` | ✅ PASS |

#### FleetService Tests

| Test ID | Test Method | Description | Result |
|---------|-------------|-------------|--------|
| TC-F01 | `addTruck_success_savesWithAvailableStatus` | New truck is saved with `AVAILABLE` status by default | ✅ PASS |
| TC-F02 | `addTruck_correctFields_arePersistedProperly` | Truck type and capacity are persisted correctly | ✅ PASS |
| TC-F03 | `addDriver_success_createsUserAndDriver` | Adding a driver creates both a `User` account and a `Driver` profile | ✅ PASS |
| TC-F04 | `addDriver_duplicateEmail_throwsException` | Duplicate email throws `IllegalArgumentException("Email is already registered")` | ✅ PASS |
| TC-F05 | `addDriver_passwordIsEncoded_beforeSave` | Driver's password is hashed using BCrypt before being saved to the database | ✅ PASS |

#### AdminService Tests

| Test ID | Test Method | Description | Result |
|---------|-------------|-------------|--------|
| TC-A01 | `getAllStaff_returnsOnlyStaffRoles` | Only `OPERATIONS`, `DISPATCHER` and `MANAGER` roles are returned (not DRIVER) | ✅ PASS |
| TC-A02 | `createStaff_success` | New staff user is created with hashed password and `active=true` | ✅ PASS |
| TC-A03 | `createStaff_emailExists_throwsException` | Duplicate email throws `IllegalArgumentException("Email is already registered")` | ✅ PASS |
| TC-A04 | `deactivateStaff_success` | Deactivating a user sets their `active` flag to `false` (soft delete) | ✅ PASS |

#### AuditService Tests

| Test ID | Test Method | Description | Result |
|---------|-------------|-------------|--------|
| TC-AU01 | `logChange_savesWhenValuesDiffer` | Audit entry is saved when old value differs from new value | ✅ PASS |
| TC-AU02 | `logChange_doesNotSaveWhenValuesAreSame` | No entry saved when old and new values are identical | ✅ PASS |
| TC-AU03 | `logChange_doesNotSaveWhenBothValuesAreNull` | No entry saved when both old and new values are null | ✅ PASS |
| TC-AU04 | `getShipmentAuditHistory_returnsList` | Returns ordered audit history for a given shipment ID | ✅ PASS |

#### PodService Tests

| Test ID | Test Method | Description | Result |
|---------|-------------|-------------|--------|
| TC-P01 | `uploadPod_success` | File is saved to disk and metadata persisted with correct filename pattern | ✅ PASS |
| TC-P02 | `uploadPod_shipmentNotFound_throwsException` | Invalid shipment ID throws `RuntimeException("Shipment not found")` | ✅ PASS |
| TC-P03 | `getShipmentPods_returnsList` | Returns all POD records linked to a given shipment | ✅ PASS |

#### TrackingService Tests

| Test ID | Test Method | Description | Result |
|---------|-------------|-------------|--------|
| TC-T01 | `updateStatus_changesStatusAndSavesEvent` | Status is updated and a `StatusEvent` entry is appended to the timeline | ✅ PASS |
| TC-T02 | `updateStatus_delivered_freesDriverAndTruck` | On `DELIVERED`, assigned driver and truck are freed to `AVAILABLE` | ✅ PASS |
| TC-T03 | `updateStatus_shipmentNotFound_throwsException` | Invalid shipment ID throws `RuntimeException("Shipment not found")` | ✅ PASS |
| TC-T04 | `updateStatus_alreadyDelivered_throwsException` | Updating status of a `DELIVERED` shipment throws a state machine exception | ✅ PASS |
| TC-T05 | `getShipmentTimeline_returnsOrderedEvents` | Timeline events are returned in chronological (ascending) order | ✅ PASS |

#### ReportService Tests

| Test ID | Test Method | Description | Result |
|---------|-------------|-------------|--------|
| TC-R01 | `getSummaryReport_returnsCorrectTotals` | Total shipments, delivered, and exceptions counts are correct | ✅ PASS |
| TC-R02 | `getSummaryReport_countsActiveDrivers` | Only `AVAILABLE` and `ON_TRIP` drivers are counted as active | ✅ PASS |
| TC-R03 | `getSummaryReport_countsAvailableTrucks` | Only `AVAILABLE` trucks are counted | ✅ PASS |
| TC-R04 | `getSummaryReport_groupsByStatus` | Shipments are grouped correctly by their status in the map | ✅ PASS |
| TC-R05 | `getSummaryReport_emptyDatabase_returnsZeroes` | Empty database returns a valid report with all-zero metrics | ✅ PASS |

### 3.4 Unit Test Execution Summary

```
[INFO] Tests run: 41, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
[INFO] Total time: 5.559 s
[INFO] Finished at: 2026-04-26T20:50:22+05:30
```

| Metric | Count |
|--------|-------|
| **Total Test Classes** | 8 |
| **Total Tests** | 41 |
| **Passed** | 41 ✅ |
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

### 4.5 Manager Exclusive Features
| Test ID | Description | Expected Result | Actual Result | Status |
|---------|-------------|-----------------|---------------|--------|
| TC-M13 | Manager views "Manage Staff" in sidebar | Sidebar shows "Manage Staff" only for `MANAGER` role | As expected | ✅ PASS |
| TC-M14 | Manager creates a new Operations staff | New user created with hashed password and `active=true` | As expected | ✅ PASS |
| TC-M15 | Manager deactivates a staff member | User's `active` flag set to `false`, account login blocked | As expected | ✅ PASS |
| TC-M16 | Manager views Reports dashboard | Reports modal shows live shipment stats and fleet availability | As expected | ✅ PASS |
| TC-M17 | Operations user cannot access `/api/admin/**` | Returns `403 Forbidden` for non-Manager roles | As expected | ✅ PASS |

---

## 5. Overall Summary

| Testing Type | Total | Passed | Failed |
|--------------|-------|--------|--------|
| **Unit Tests (Automated)** | 41 | 41 ✅ | 0 |
| **Manual Functional Tests** | 17 | 17 ✅ | 0 |
| **Grand Total** | **58** | **58 ✅** | **0** |

---

## 6. Known Limitations & Future Work

- **Integration Tests**: Spring Boot `@SpringBootTest` integration tests with an in-memory H2 database are not yet implemented.
- **Controller Tests**: `@WebMvcTest` tests for REST API layer (request validation, HTTP status codes) not yet implemented.
- **Frontend Validation**: Some form fields in the HTML UI could have stricter client-side validation before API submission.

---

## 7. Conclusion

The NorthHaul system passes all **41 automated unit tests** across **8 service test classes** and all **17 manual functional tests**, for a grand total of **58/58 tests passing**. The core business logic for shipment management, driver dispatch, fleet management, proof-of-delivery, staff administration, audit trail, tracking, and system reporting is validated and functioning correctly. The system is stable for demonstration and initial Phase 1 rollout.
