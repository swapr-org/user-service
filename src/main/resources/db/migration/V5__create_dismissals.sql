CREATE TABLE dismissals (
  user_id uuid NOT NULL REFERENCES profiles (id) ON DELETE CASCADE,
  listing_id uuid NOT NULL,
  dismissed_at timestamptz NOT NULL DEFAULT now(),
  PRIMARY KEY (user_id, listing_id)
);
