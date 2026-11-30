CREATE TABLE user_identities (
                                 id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
                                 email varchar(254) NOT NULL CHECK (btrim(email) <> ''),
                                 password_hash text NOT NULL,
                                 role varchar(20) NOT NULL CHECK (role IN ('CLAIMANT', 'CLAIMS_STAFF')),
                                 created_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX user_identities_email_idx
    ON user_identities (lower(email));

-- The service checks claimant and staff roles before writing these references.
CREATE TABLE claims (
                        id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
                        reference varchar(40) NOT NULL UNIQUE CHECK (btrim(reference) <> ''),
                        claimant_id uuid NOT NULL REFERENCES user_identities (id),
                        assigned_staff_id uuid REFERENCES user_identities (id),
                        claim_type varchar(16) NOT NULL CHECK (claim_type IN ('MOTOR', 'PROPERTY')),
                        incident_date date NOT NULL,
                        incident_description text NOT NULL CHECK (btrim(incident_description) <> ''),
                        status varchar(24) NOT NULL DEFAULT 'SUBMITTED'
                            CHECK (status IN ('SUBMITTED', 'UNDER_REVIEW', 'AWAITING_INFORMATION', 'APPROVED', 'REJECTED')),
                        version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
                        created_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        CHECK ((status = 'SUBMITTED') = (assigned_staff_id IS NULL))
);

CREATE INDEX claims_claimant_idx ON claims (claimant_id, created_at DESC);
CREATE INDEX claims_staff_queue_idx ON claims (status, assigned_staff_id, created_at);

-- The application inserts each event in the same transaction as its claim
-- change and treats history as append-only. The API projects a safe timeline.
CREATE TABLE claim_history (
                               id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                               claim_id uuid NOT NULL REFERENCES claims (id),
                               actor_identity_id uuid NOT NULL REFERENCES user_identities (id),
                               action varchar(24) NOT NULL CHECK (action IN (
                                   'SUBMITTED', 'PICKED_UP', 'INFORMATION_REQUESTED',
                                   'INFORMATION_PROVIDED', 'APPROVED', 'REJECTED'
                                   )),
    previous_status varchar(24) CHECK (
        previous_status IN ('SUBMITTED', 'UNDER_REVIEW', 'AWAITING_INFORMATION', 'APPROVED', 'REJECTED')
    ),
    next_status varchar(24) NOT NULL CHECK (
        next_status IN ('SUBMITTED', 'UNDER_REVIEW', 'AWAITING_INFORMATION', 'APPROVED', 'REJECTED')
    ),
    details text,
    request_event_id bigint,
    occurred_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (claim_id, id),
    UNIQUE (request_event_id),
    FOREIGN KEY (claim_id, request_event_id) REFERENCES claim_history (claim_id, id),
    CHECK ((action = 'SUBMITTED') = (previous_status IS NULL)),
    CHECK ((action = 'INFORMATION_PROVIDED') = (request_event_id IS NOT NULL)),
    CHECK (
        action NOT IN ('INFORMATION_REQUESTED', 'INFORMATION_PROVIDED', 'REJECTED')
        OR (details IS NOT NULL AND btrim(details) <> '')
    )
);

CREATE UNIQUE INDEX claim_history_one_submission_idx
    ON claim_history (claim_id) WHERE action = 'SUBMITTED';