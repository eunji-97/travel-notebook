-- One-time migration for an existing database initialized from the old 001 schema.
-- Preserves all rows. Do not run on a fresh database created from the updated 001 schema.
-- Run as a database user with ALTER privileges, then keep this file as the migration record.

ALTER TABLE regions DROP FOREIGN KEY fk_regions_parent;
ALTER TABLE places DROP FOREIGN KEY fk_places_region;
ALTER TABLE travel_records DROP FOREIGN KEY fk_travel_records_user;
ALTER TABLE travel_records DROP FOREIGN KEY fk_travel_records_place;
ALTER TABLE record_photos DROP FOREIGN KEY fk_record_photos_record;
ALTER TABLE record_stays DROP FOREIGN KEY fk_record_stays_record;
ALTER TABLE record_stays DROP FOREIGN KEY fk_record_stays_accommodation;
ALTER TABLE friend_requests DROP FOREIGN KEY fk_friend_requests_requester;
ALTER TABLE friend_requests DROP FOREIGN KEY fk_friend_requests_recipient;
ALTER TABLE friendships DROP FOREIGN KEY fk_friendships_low;
ALTER TABLE friendships DROP FOREIGN KEY fk_friendships_high;
ALTER TABLE friend_favorites DROP FOREIGN KEY fk_friend_favorites_user;
ALTER TABLE friend_favorites DROP FOREIGN KEY fk_friend_favorites_friend;
ALTER TABLE bookmarks DROP FOREIGN KEY fk_bookmarks_user;
ALTER TABLE bookmarks DROP FOREIGN KEY fk_bookmarks_record;

ALTER TABLE travel_records
    ADD COLUMN visibility VARCHAR(16) NOT NULL DEFAULT 'private' AFTER review,
    ADD CONSTRAINT chk_travel_records_visibility
        CHECK (visibility IN ('public', 'friends', 'private')),
    ADD KEY idx_travel_records_visibility_visited (visibility, visited_on DESC);
