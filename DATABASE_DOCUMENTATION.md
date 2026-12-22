# Database Documentation

## Database

Name: `krishinetra`

Created by `database/schema.sql`.

## Tables

### `users`

| Column | Type | Purpose |
|---|---|---|
| `id` | INT AUTO_INCREMENT PK | User ID |
| `name` | VARCHAR(100) | Farmer/admin name |
| `email` | VARCHAR(150) UNIQUE | Login email |
| `password_hash` | VARCHAR(255) | BCrypt hash (never plain password) |
| `role` | ENUM('FARMER','ADMIN') | Role-based user type |
| `language` | VARCHAR(10) | `en` or `kn` |
| `created_at` | TIMESTAMP | Registration time |

### `farmers`

| Column | Type | Purpose |
|---|---|---|
| `id` | INT PK/FK | Shared primary key referencing `users.id` |
| `phone` | VARCHAR(20) | Contact number |
| `location` | VARCHAR(150) | Farm location, also used for weather |
| `farm_size` | DECIMAL(10,2) | Farm area in acres |
| `soil_type` | VARCHAR(100) | Soil description |

Relationship: one user has one farmer profile (`1:1`).

### `crops`

| Column | Type | Purpose |
|---|---|---|
| `id` | INT AUTO_INCREMENT PK | Crop ID |
| `crop_code` | VARCHAR(50) UNIQUE | Code used by AI service, e.g. `tomato` |
| `name_en`, `name_kn` | VARCHAR(100) | Bilingual crop names |
| `season`, `description_en`, `description_kn`, `image_url` | various | Crop information |

### `detections`

| Column | Type | Purpose |
|---|---|---|
| `id` | INT AUTO_INCREMENT PK | Detection ID |
| `farmer_id` | INT FK | Farmer who scanned |
| `crop_id` | INT FK NULL | Linked crop, if found |
| `image_path` | VARCHAR(500) | Stored uploaded image path |
| `crop_code` | VARCHAR(50) | Crop sent to AI service |
| `predicted_label` | VARCHAR(150) | Raw label from model |
| `disease_name` | VARCHAR(150) | Parsed disease name from label |
| `confidence` | DECIMAL(6,4) | Model confidence |
| `model_name`, `model_version` | VARCHAR | Model traceability |
| `status`, `notes`, `created_at` | various | Record metadata |

Relationships: many detections belong to one farmer; a detection optionally links to one crop.

### `recommendations`

| Column | Type | Purpose |
|---|---|---|
| `id` | INT AUTO_INCREMENT PK | Recommendation ID |
| `detection_id` | INT FK | Parent detection |
| `title_en`, `title_kn`, `description_en`, `description_kn` | various | Bilingual guidance |
| `severity` | ENUM | LOW/MEDIUM/HIGH/INFO |

Relationship: one detection has many recommendations (`1:N`), with `ON DELETE CASCADE`.

## Core JDBC implementation

- `config/DBConnectionManager.java`: loads MySQL driver once using `Class.forName`, creates `Connection` via `DriverManager`.
- `dao/UserDao.java`: prepared statements, generated keys, transactions for registration and profile update.
- `dao/CropDao.java`: implements `CrudDao<Crop, Integer>` with full CRUD.
- `dao/DetectionDao.java`: insert/find/list/count/delete detections.
- `dao/RecommendationDao.java`: insert one/batch and find by detection.

## Transactions

- `UserDao.registerFarmer`: inserts into `users`, obtains generated ID, inserts into `farmers`, commits; rolls back on `SQLException`.
- `UserDao.updateProfile`: updates `users` and `farmers` in one transaction.
- `RecommendationDao.saveAll`: batch inserts recommendations in one transaction.

## Connection cleanup

All JDBC code uses try-with-resources for `Connection`, `PreparedStatement`, and `ResultSet`. `SQLException` is wrapped in custom `DatabaseException` and handled by `GlobalExceptionHandler`.
