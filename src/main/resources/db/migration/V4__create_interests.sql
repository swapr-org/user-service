CREATE TABLE interests (
  user_id uuid NOT NULL REFERENCES profiles (id) ON DELETE CASCADE,
  category_id uuid NOT NULL REFERENCES categories (id),
  weight double precision NOT NULL,
  PRIMARY KEY (user_id, category_id)
);
