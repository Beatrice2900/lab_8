CREATE TABLE friend_requests (
                                 id BIGSERIAL PRIMARY KEY,
                                 from_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                 to_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                 status VARCHAR(10) NOT NULL CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
                                 date TIMESTAMP NOT NULL DEFAULT now(),
                                 CHECK (from_id <> to_id)
);