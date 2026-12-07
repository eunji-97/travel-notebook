-- Travel Notebook MySQL 8.4 initial schema (11 tables).
-- Applied automatically by the MySQL Docker entrypoint on a fresh data volume.
-- Relationships use *_id columns and application validation; this schema creates no foreign-key constraints.
-- For manual initialization, use the MySQL root account because binary logging
-- requires elevated privileges to create triggers.
-- Times are UTC DATETIME(6); the application must use a UTC JDBC/session timezone.

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    kakao_user_id VARCHAR(64) COLLATE utf8mb4_0900_bin NOT NULL,
    nickname VARCHAR(100) NOT NULL,
    avatar_url TEXT NULL,
    invite_code CHAR(15) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uq_users_kakao_user_id UNIQUE (kakao_user_id),
    CONSTRAINT uq_users_invite_code UNIQUE (invite_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE regions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    parent_id BIGINT NULL,
    region_code VARCHAR(10) COLLATE utf8mb4_0900_bin NOT NULL,
    name VARCHAR(100) NOT NULL,
    level SMALLINT NOT NULL,
    boundary_geojson JSON NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_regions_region_code UNIQUE (region_code),
    CONSTRAINT chk_regions_level CHECK (
        (level = 1 AND parent_id IS NULL) OR (level = 2 AND parent_id IS NOT NULL)
    ),
    KEY idx_regions_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE places (
    id BIGINT NOT NULL AUTO_INCREMENT,
    region_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    address TEXT NULL,
    latitude DECIMAL(9,6) NOT NULL,
    longitude DECIMAL(9,6) NOT NULL,
    provider VARCHAR(32) COLLATE utf8mb4_0900_bin NULL,
    provider_place_id VARCHAR(128) COLLATE utf8mb4_0900_bin NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_places_provider_id UNIQUE (provider, provider_place_id),
    CONSTRAINT chk_places_provider_pair CHECK (
        (provider IS NULL AND provider_place_id IS NULL) OR
        (provider IS NOT NULL AND provider_place_id IS NOT NULL)
    ),
    KEY idx_places_region (region_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE travel_records (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    place_id BIGINT NOT NULL,
    visited_on DATE NOT NULL,
    companion_type VARCHAR(16) NOT NULL,
    review TEXT NULL,
    visibility VARCHAR(16) NOT NULL DEFAULT 'private',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT chk_travel_records_companion CHECK (companion_type IN ('solo', 'family', 'friends')),
    CONSTRAINT chk_travel_records_visibility CHECK (visibility IN ('public', 'friends', 'private')),
    KEY idx_travel_records_user_visited (user_id, visited_on DESC),
    KEY idx_travel_records_place (place_id),
    KEY idx_travel_records_visibility_visited (visibility, visited_on DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE record_photos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    record_id BIGINT NOT NULL,
    storage_key VARCHAR(512) COLLATE utf8mb4_0900_bin NOT NULL,
    sort_order SMALLINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_record_photos_storage_key UNIQUE (storage_key),
    CONSTRAINT uq_record_photos_record_order UNIQUE (record_id, sort_order),
    CONSTRAINT chk_record_photos_order CHECK (sort_order BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE accommodations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    address TEXT NULL,
    type VARCHAR(16) NOT NULL,
    latitude DECIMAL(9,6) NULL,
    longitude DECIMAL(9,6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT chk_accommodations_type CHECK (type IN ('hotel', 'guesthouse', 'pension', 'camping', 'other'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE record_stays (
    id BIGINT NOT NULL AUTO_INCREMENT,
    record_id BIGINT NOT NULL,
    accommodation_id BIGINT NOT NULL,
    check_in DATE NOT NULL,
    check_out DATE NOT NULL,
    nightly_price DECIMAL(12,2) NULL,
    currency CHAR(3) CHARACTER SET ascii COLLATE ascii_bin NOT NULL DEFAULT 'KRW',
    memo TEXT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_record_stays_record UNIQUE (record_id),
    CONSTRAINT chk_record_stays_dates CHECK (check_out >= check_in),
    CONSTRAINT chk_record_stays_price CHECK (nightly_price IS NULL OR nightly_price >= 0),
    KEY idx_record_stays_accommodation (accommodation_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE friend_requests (
    id BIGINT NOT NULL AUTO_INCREMENT,
    requester_id BIGINT NOT NULL,
    recipient_id BIGINT NOT NULL,
    status VARCHAR(16) NOT NULL,
    responded_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT chk_friend_requests_status CHECK (status IN ('pending', 'accepted', 'rejected', 'cancelled')),
    KEY idx_friend_requests_requester (requester_id),
    KEY idx_friend_requests_recipient_status (recipient_id, status, created_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- NULL in non-pending rows permits multiple historical requests for the same pair.
CREATE UNIQUE INDEX uq_friend_requests_pending_pair ON friend_requests (
    ((CASE WHEN status = 'pending' THEN LEAST(requester_id, recipient_id) ELSE NULL END)),
    ((CASE WHEN status = 'pending' THEN GREATEST(requester_id, recipient_id) ELSE NULL END))
);

CREATE TABLE friendships (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_low_id BIGINT NOT NULL,
    user_high_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uq_friendships_pair UNIQUE (user_low_id, user_high_id),
    KEY idx_friendships_high (user_high_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE friend_favorites (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    friend_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uq_friend_favorites_pair UNIQUE (user_id, friend_id),
    KEY idx_friend_favorites_friend (friend_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE bookmarks (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    record_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uq_bookmarks_user_record UNIQUE (user_id, record_id),
    KEY idx_bookmarks_user_created (user_id, created_at DESC),
    KEY idx_bookmarks_record (record_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

DELIMITER $$

CREATE TRIGGER trg_friend_requests_no_self_insert
BEFORE INSERT ON friend_requests FOR EACH ROW
BEGIN
    IF NEW.requester_id = NEW.recipient_id THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Cannot request friendship with yourself';
    END IF;
END$$

CREATE TRIGGER trg_friend_requests_no_self_update
BEFORE UPDATE ON friend_requests FOR EACH ROW
BEGIN
    IF NEW.requester_id = NEW.recipient_id THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Cannot request friendship with yourself';
    END IF;
END$$

CREATE TRIGGER trg_friendships_order_insert
BEFORE INSERT ON friendships FOR EACH ROW
BEGIN
    IF NEW.user_low_id >= NEW.user_high_id THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Friendship IDs must be ordered low to high';
    END IF;
END$$

CREATE TRIGGER trg_friendships_order_update
BEFORE UPDATE ON friendships FOR EACH ROW
BEGIN
    IF NEW.user_low_id >= NEW.user_high_id THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Friendship IDs must be ordered low to high';
    END IF;
END$$

CREATE TRIGGER trg_friend_favorites_no_self_insert
BEFORE INSERT ON friend_favorites FOR EACH ROW
BEGIN
    IF NEW.user_id = NEW.friend_id THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Cannot favorite yourself';
    END IF;
END$$

CREATE TRIGGER trg_friend_favorites_no_self_update
BEFORE UPDATE ON friend_favorites FOR EACH ROW
BEGIN
    IF NEW.user_id = NEW.friend_id THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Cannot favorite yourself';
    END IF;
END$$

-- The original travel record remains owned by its author when a friendship ends.
CREATE TRIGGER trg_friendships_cleanup_delete
AFTER DELETE ON friendships FOR EACH ROW
BEGIN
    DELETE FROM friend_favorites
    WHERE (user_id = OLD.user_low_id AND friend_id = OLD.user_high_id)
       OR (user_id = OLD.user_high_id AND friend_id = OLD.user_low_id);

    DELETE b FROM bookmarks AS b
    JOIN travel_records AS r ON r.id = b.record_id
    WHERE (b.user_id = OLD.user_low_id AND r.user_id = OLD.user_high_id)
       OR (b.user_id = OLD.user_high_id AND r.user_id = OLD.user_low_id);
END$$

DELIMITER ;
