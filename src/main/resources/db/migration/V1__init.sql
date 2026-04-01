-- ============================================================
-- Khởi tạo toàn bộ schema cho hệ thống quản lý wellness café
-- ExperienceType là bảng riêng, admin có thể thêm/sửa/xóa
-- ============================================================

CREATE TABLE customer (
    id          VARCHAR(36)  NOT NULL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    phone       VARCHAR(20),
    email       VARCHAR(255),
    created_at  DATETIME(6)  NOT NULL
);

CREATE TABLE scent_category (
    id            VARCHAR(36)  NOT NULL PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    description   TEXT,
    is_active     BOOLEAN      NOT NULL DEFAULT TRUE,
    display_order INT          NOT NULL DEFAULT 0,
    created_at    DATETIME(6)  NOT NULL
);

-- Loại trải nghiệm do admin quản lý (không phải enum cố định)
CREATE TABLE experience_type (
    id            VARCHAR(36)  NOT NULL PRIMARY KEY,
    name          VARCHAR(100) NOT NULL UNIQUE,
    description   VARCHAR(255),
    is_active     BOOLEAN      NOT NULL DEFAULT TRUE,
    display_order INT          NOT NULL DEFAULT 0,
    created_at    DATETIME(6)  NOT NULL
);

CREATE TABLE track (
    id                 VARCHAR(36)  NOT NULL PRIMARY KEY,
    category_id        VARCHAR(36)  NOT NULL,
    experience_type_id VARCHAR(36)  NOT NULL,
    title              VARCHAR(255) NOT NULL,
    file_path          VARCHAR(500) NOT NULL,
    duration_seconds   INT,
    track_order        INT          NOT NULL DEFAULT 0,
    is_active          BOOLEAN      NOT NULL DEFAULT TRUE,
    uploaded_at        DATETIME(6)  NOT NULL,
    CONSTRAINT fk_track_category   FOREIGN KEY (category_id)        REFERENCES scent_category (id),
    CONSTRAINT fk_track_exp_type   FOREIGN KEY (experience_type_id) REFERENCES experience_type (id)
);

CREATE TABLE ipad_device (
    id           VARCHAR(36) NOT NULL PRIMARY KEY,
    seat_number  INT         NOT NULL UNIQUE,
    name         VARCHAR(255),
    status       VARCHAR(20) NOT NULL DEFAULT 'IDLE',
    last_seen_at DATETIME(6)
);

CREATE TABLE session (
    id                 VARCHAR(36) NOT NULL PRIMARY KEY,
    customer_id        VARCHAR(36),
    ipad_id            VARCHAR(36),
    category_id        VARCHAR(36),
    experience_type_id VARCHAR(36),
    duration_minutes   INT         NOT NULL,
    started_at         DATETIME(6),
    ended_at           DATETIME(6),
    status             VARCHAR(20) NOT NULL DEFAULT 'WAITING',
    created_at         DATETIME(6) NOT NULL,
    CONSTRAINT fk_session_customer FOREIGN KEY (customer_id)        REFERENCES customer (id),
    CONSTRAINT fk_session_ipad     FOREIGN KEY (ipad_id)            REFERENCES ipad_device (id),
    CONSTRAINT fk_session_category FOREIGN KEY (category_id)        REFERENCES scent_category (id),
    CONSTRAINT fk_session_exp_type FOREIGN KEY (experience_type_id) REFERENCES experience_type (id)
);

CREATE TABLE session_history (
    id                 VARCHAR(36) NOT NULL PRIMARY KEY,
    session_id         VARCHAR(36),
    customer_id        VARCHAR(36),
    category_id        VARCHAR(36),
    experience_type_id VARCHAR(36),
    actual_minutes     INT,
    used_at            DATETIME(6) NOT NULL,
    CONSTRAINT fk_history_session  FOREIGN KEY (session_id)         REFERENCES session (id),
    CONSTRAINT fk_history_customer FOREIGN KEY (customer_id)        REFERENCES customer (id),
    CONSTRAINT fk_history_category FOREIGN KEY (category_id)        REFERENCES scent_category (id),
    CONSTRAINT fk_history_exp_type FOREIGN KEY (experience_type_id) REFERENCES experience_type (id)
);
