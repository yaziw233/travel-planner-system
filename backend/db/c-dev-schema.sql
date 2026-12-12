-- 成员 C 的本地联调表结构。请选用独立空库手动执行。
-- 正式环境统一使用成员 D 提供的建表和初始化脚本。

CREATE TABLE users (
    user_id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    email VARCHAR(254),
    phone VARCHAR(32),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    system_role VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    UNIQUE (username),
    UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE trips (
    trip_id BIGINT NOT NULL AUTO_INCREMENT,
    creator_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    planned_people INT NOT NULL,
    description VARCHAR(500),
    budget DECIMAL(10,2),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (trip_id),
    FOREIGN KEY (creator_id) REFERENCES users (user_id),
    CHECK (end_date >= start_date),
    CHECK (planned_people > 0),
    CHECK (budget >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE trip_members (
    member_id BIGINT NOT NULL AUTO_INCREMENT,
    trip_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'MEMBER',
    can_edit_itinerary BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    joined_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (member_id),
    UNIQUE (trip_id, user_id),
    FOREIGN KEY (trip_id) REFERENCES trips (trip_id),
    FOREIGN KEY (user_id) REFERENCES users (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE pois (
    poi_id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    city VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    address VARCHAR(255),
    latitude DECIMAL(9,6),
    longitude DECIMAL(9,6),
    intro TEXT,
    suggested_duration INT,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    PRIMARY KEY (poi_id),
    INDEX idx_poi_city_category (city, category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE favorite_pois (
    user_id BIGINT NOT NULL,
    poi_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, poi_id),
    FOREIGN KEY (user_id) REFERENCES users (user_id),
    FOREIGN KEY (poi_id) REFERENCES pois (poi_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE itinerary_items (
    item_id BIGINT NOT NULL AUTO_INCREMENT,
    trip_id BIGINT NOT NULL,
    activity_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    name VARCHAR(100) NOT NULL,
    activity_type VARCHAR(30),
    poi_id BIGINT,
    location_name VARCHAR(150),
    location_address VARCHAR(255),
    notes VARCHAR(500),
    version INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (item_id),
    FOREIGN KEY (trip_id) REFERENCES trips (trip_id),
    FOREIGN KEY (poi_id) REFERENCES pois (poi_id),
    INDEX idx_itinerary_trip_date_start (trip_id, activity_date, start_time),
    CHECK (end_time > start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE operation_logs (
    log_id BIGINT NOT NULL AUTO_INCREMENT,
    operator_id BIGINT NOT NULL,
    trip_id BIGINT,
    action_type VARCHAR(30) NOT NULL,
    target_type VARCHAR(30) NOT NULL,
    target_id BIGINT NOT NULL,
    before_data JSON,
    after_data JSON,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (log_id),
    FOREIGN KEY (operator_id) REFERENCES users (user_id),
    FOREIGN KEY (trip_id) REFERENCES trips (trip_id),
    INDEX idx_log_trip_time (trip_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
