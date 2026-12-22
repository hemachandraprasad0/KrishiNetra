# Java OOP Implementation Map

This document maps each college Java OOP requirement to real code in the KrishiNetra backend.

## OOP I

| Concept | Where implemented | Notes |
|---|---|---|
| Classes and objects | `model/User.java`, `Farmer.java`, `Admin.java`, `Crop.java`, `Detection.java`, `Recommendation.java` | Entities are instantiated in DAOs and services, e.g. `new Farmer()` in `UserDao.mapUser`. |
| Constructors | `User.java`, `Farmer.java`, `Admin.java`, `Crop.java`, `Detection.java` | No-arg constructors for JDBC mapping and parameterized constructors for creation. |
| Encapsulation | All model classes | Private fields with public getters/setters. `DBConnectionManager` keeps DB config private and final. |
| Access modifiers | Backend classes | `private` fields/methods, `public` API methods, `protected` not needed; utility classes use private constructors. |
| `static` | `User.userCount`, `PasswordUtil.ENCODER`, `ApiResponse.ok/error/map`, `DBConnectionManager.loadDriverOnce` | Shared state/helpers and static factory methods. |
| `final` | `PasswordUtil.ENCODER`, `DBConnectionManager` config fields, `DetectionService` injected dependencies | Immutable references/config after construction. |
| Method overloading | `User.getDisplayName()` and `getDisplayName(boolean includeRole)`; `Farmer`/`Detection` constructors | Same method name with different signatures. |

## OOP II

| Concept | Where implemented | Notes |
|---|---|---|
| Inheritance | `Farmer extends User`, `Admin extends User` | Shares common user fields/behavior. |
| Method overriding | `Farmer.getDashboardTitle/getRole`, `Admin.getDashboardTitle/getRole` | Subclasses provide role-specific behavior. |
| Polymorphism | `AuthService.sanitizeUser(User user)` | Calls `user.getRole()` and `user.getDashboardTitle()` dynamically; `User` reference can hold `Farmer` or `Admin`. `DetectionService` injects `RecommendationService` interface. |
| Abstract classes | `model/User.java` | Abstract base class with abstract `getDashboardTitle()`. Cannot be instantiated directly. |
| Interfaces | `dao/CrudDao.java`, `service/RecommendationService.java` | Generic DAO contract and recommendation service contract. |
| Packages | `com.krishinetra.model`, `.dao`, `.service`, `.controller`, `.config`, `.exception`, `.util` | Layered package structure. |

## Advanced Java

| Concept | Where implemented | Notes |
|---|---|---|
| Collections | `Detection.recommendations` (`List`), `DetectionService.getHistory` (`ArrayList`), `WeatherService` forecast lists, `CropDao.findAll` | Uses `List`, `ArrayList`, `LinkedHashMap`. |
| Generics | `CrudDao<T, ID>`, `ApiResponse<T>` | Generic DAO and generic API response wrapper. |
| Enums | `model/Role.java`, `model/Severity.java` | Fixed sets of roles and severity levels. |
| File handling | `DetectionService.saveFile`, `WebConfig.addResourceHandlers` | Creates upload directory, copies uploaded file, serves images. |
| Exception handling | `GlobalExceptionHandler`, DAOs, services | `try/catch`, `try-with-resources`, JDBC `SQLException` handling. |
| Custom exceptions | `DatabaseException`, `ValidationException`, `ResourceNotFoundException`, `AiServiceException` | Domain-specific error types mapped to HTTP responses. |

## Additional real-world OOP notes

- `RuleBasedRecommendationService` implements `RecommendationService`, so a different recommendation strategy can replace it without changing `DetectionService`.
- `DBConnectionManager` handles JDBC connection creation centrally; DAOs depend on it but do not know connection string details.
- Transactions in `UserDao.registerFarmer` and `RecommendationDao.saveAll` show disciplined exception handling with rollback.
