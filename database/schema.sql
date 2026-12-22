-- KrishiNetra MySQL schema
CREATE DATABASE IF NOT EXISTS krishinetra_app CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE krishinetra_app;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('FARMER', 'ADMIN') NOT NULL DEFAULT 'FARMER',
    language VARCHAR(10) NOT NULL DEFAULT 'en',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS farmers (
    id INT PRIMARY KEY,
    phone VARCHAR(20),
    location VARCHAR(150),
    farm_size DECIMAL(10,2),
    soil_type VARCHAR(100),
    CONSTRAINT fk_farmers_user FOREIGN KEY (id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS crops (
    id INT AUTO_INCREMENT PRIMARY KEY,
    crop_code VARCHAR(50) NOT NULL UNIQUE,
    name_en VARCHAR(100) NOT NULL,
    name_kn VARCHAR(100) NOT NULL,
    season VARCHAR(50),
    description_en TEXT,
    description_kn TEXT,
    image_url VARCHAR(500)
);

CREATE TABLE IF NOT EXISTS detections (
    id INT AUTO_INCREMENT PRIMARY KEY,
    farmer_id INT NOT NULL,
    crop_id INT NULL,
    image_path VARCHAR(500),
    crop_code VARCHAR(50),
    predicted_label VARCHAR(150),
    disease_name VARCHAR(150),
    confidence DECIMAL(6,4),
    model_name VARCHAR(100),
    model_version VARCHAR(50),
    status VARCHAR(30) NOT NULL DEFAULT 'COMPLETED',
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_detections_farmer FOREIGN KEY (farmer_id) REFERENCES farmers(id) ON DELETE CASCADE,
    CONSTRAINT fk_detections_crop FOREIGN KEY (crop_id) REFERENCES crops(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS recommendations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    detection_id INT NOT NULL,
    title_en VARCHAR(200) NOT NULL,
    title_kn VARCHAR(200) NOT NULL,
    description_en TEXT NOT NULL,
    description_kn TEXT NOT NULL,
    severity ENUM('LOW', 'MEDIUM', 'HIGH', 'INFO') NOT NULL DEFAULT 'INFO',
    CONSTRAINT fk_recommendations_detection FOREIGN KEY (detection_id) REFERENCES detections(id) ON DELETE CASCADE
);

INSERT INTO crops (crop_code, name_en, name_kn, season, description_en, description_kn, image_url) VALUES
('apple', 'Apple', 'ಸೇಬು', 'Temperate', 'Apple trees prefer cool climates and well-drained soil. Monitor for scab, rust, and rot.', 'ಸೇಬು ಮರಗಳು ತಂಪಾದ ಹವಾಮಾನ ಮತ್ತು ಚೆನ್ನಾಗಿ ನೀರು ಹರಿಯುವ ಮಣ್ಣನ್ನು ಇಷ್ಟಪಡುತ್ತವೆ. ಸ್ಕ್ಯಾಬ್, ರಸ್ಟ್ ಮತ್ತು ಕೊಳೆತೆಯನ್ನು ಗಮನಿಸಿ.', 'https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?w=800'),
('tomato', 'Tomato', 'ಟೊಮೇಟೊ', 'Warm season', 'Tomatoes need full sun and regular watering. Common issues include blight, leaf mold, and viral diseases.', 'ಟೊಮೇಟೊಗೆ ಪೂರ್ಣ ಸೂರ್ಯನ ಬೆಳಕು ಮತ್ತು ನಿಯಮಿತ ನೀರು ಬೇಕು. ಸಾಮಾನ್ಯ ಸಮಸ್ಯೆಗಳು ಬ್ಲೈಟ್, ಎಲೆ ಅಚ್ಚು ಮತ್ತು ವೈರಸ್ ರೋಗಗಳು.', 'https://images.unsplash.com/photo-1546094096-0df4bcaaa337?w=800'),
('potato', 'Potato', 'ಆಲೂಗಡ್ಡೆ', 'Cool season', 'Potatoes grow best in loose, fertile soil. Watch for early and late blight.', 'ಆಲೂಗಡ್ಡೆ ಸಡಿಲವಾದ ಫಲವತ್ತಾದ ಮಣ್ಣಿನಲ್ಲಿ ಚೆನ್ನಾಗಿ ಬೆಳೆಯುತ್ತದೆ. ಮುಂಚಿನ ಮತ್ತು ತಡವಾದ ಬ್ಲೈಟ್ ಅನ್ನು ಗಮನಿಸಿ.', 'https://images.unsplash.com/photo-1518977676601-b53f82aba655?w=800'),
('grape', 'Grape', 'ದ್ರಾಕ್ಷಿ', 'Warm season', 'Grapes require pruning and good air circulation. Monitor for black rot and leaf blight.', 'ದ್ರಾಕ್ಷಿಗೆ ಕತ್ತರಿಸುವಿಕೆ ಮತ್ತು ಉತ್ತಮ ಗಾಳಿ ಸಂಚಾರ ಬೇಕು. ಕಪ್ಪು ಕೊಳೆತ ಮತ್ತು ಎಲೆ ಬ್ಲೈಟ್ ಅನ್ನು ಗಮನಿಸಿ.', 'https://images.unsplash.com/photo-1537640538966-79f369143f8f?w=800'),
('maize', 'Maize', 'ಜೋಳ', 'Kharif', 'Maize needs warm weather and nitrogen-rich soil. Watch for rust and leaf blight.', 'ಜೋಳಕ್ಕೆ ಬೆಚ್ಚಗಿನ ಹವಾಮಾನ ಮತ್ತು ಸಾರಜನಕ ಸಮೃದ್ಧ ಮಣ್ಣು ಬೇಕು. ರಸ್ಟ್ ಮತ್ತು ಎಲೆ ಬ್ಲೈಟ್ ಅನ್ನು ಗಮನಿಸಿ.', 'https://images.unsplash.com/photo-1551754655-cd27e38d2076?w=800'),
('cherry', 'Cherry', 'ಚೆರ್ರಿ', 'Temperate', 'Cherry trees need chill hours and good drainage. Powdery mildew can affect leaves.', 'ಚೆರ್ರಿ ಮರಗಳಿಗೆ ತಂಪು ಗಂಟೆಗಳು ಮತ್ತು ಉತ್ತಮ ನೀರು ಹರಿವು ಬೇಕು. ಪೌಡರಿ ಮಿಲ್ಡ್ಯೂ ಎಲೆಗಳ ಮೇಲೆ ಪರಿಣಾಮ ಬೀರಬಹುದು.', 'https://images.unsplash.com/photo-1528821128474-27f963b062bf?w=800'),
('peach', 'Peach', 'ಪೀಚ್', 'Temperate', 'Peaches prefer sunny locations. Bacterial spot can damage leaves and fruit.', 'ಪೀಚ್ ಸೂರ್ಯನ ಸ್ಥಳಗಳನ್ನು ಇಷ್ಟಪಡುತ್ತದೆ. ಬ್ಯಾಕ್ಟೀರಿಯಾದ ಕಲೆ ಎಲೆಗಳು ಮತ್ತು ಹಣ್ಣುಗಳಿಗೆ ಹಾನಿ ಮಾಡಬಹುದು.', 'https://images.unsplash.com/photo-1595743825637-cdafc8ad4173?w=800'),
('bell_pepper', 'Bell Pepper', 'ದೊಣ್ಣೆ ಮೆಣಸಿನಕಾಯಿ', 'Warm season', 'Bell peppers need warmth and consistent moisture. Bacterial spot is a common issue.', 'ದೊಣ್ಣೆ ಮೆಣಸಿನಕಾಯಿಗೆ ಉಷ್ಣತೆ ಮತ್ತು ಸ್ಥಿರ ತೇವಾಂಶ ಬೇಕು. ಬ್ಯಾಕ್ಟೀರಿಯಾದ ಕಲೆ ಸಾಮಾನ್ಯ ಸಮಸ್ಯೆ.', 'https://images.unsplash.com/photo-1563565375-f3fdfdbefa83?w=800'),
('strawberry', 'Strawberry', 'ಸ್ಟ್ರಾಬೆರಿ', 'Cool season', 'Strawberries need well-drained soil and sunlight. Leaf scorch can reduce yield.', 'ಸ್ಟ್ರಾಬೆರಿಗೆ ಚೆನ್ನಾಗಿ ನೀರು ಹರಿಯುವ ಮಣ್ಣು ಮತ್ತು ಸೂರ್ಯನ ಬೆಳಕು ಬೇಕು. ಎಲೆ ಸುಟ್ಟುವುದು ಇಳುವರಿಯನ್ನು ಕಡಿಮೆ ಮಾಡಬಹುದು.', 'https://images.unsplash.com/photo-1464965911861-746a04b4bca6?w=800'),
('rice', 'Rice', 'ಅಕ್ಕಿ', 'Kharif', 'Rice is a staple crop grown in flooded fields. Monitor water levels and nutrient balance.', 'ಅಕ್ಕಿ ನೀರು ನಿಲ್ಲುವ ಹೊಲಗಳಲ್ಲಿ ಬೆಳೆಯುವ ಪ್ರಮುಖ ಬೆಳೆ. ನೀರಿನ ಮಟ್ಟ ಮತ್ತು ಪೋಷಕಾಂಶ ಸಮತೋಲನವನ್ನು ಗಮನಿಸಿ.', 'https://images.unsplash.com/photo-1536304993881-ff6e9eefa2a6?w=800')
ON DUPLICATE KEY UPDATE name_en=VALUES(name_en), name_kn=VALUES(name_kn), season=VALUES(season), description_en=VALUES(description_en), description_kn=VALUES(description_kn), image_url=VALUES(image_url);
