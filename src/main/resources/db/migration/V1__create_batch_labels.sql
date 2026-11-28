CREATE TABLE batch_labels (
    reference text PRIMARY KEY CHECK (reference ~ '^[A-Z][A-Z0-9-]{2,23}$'),
    quantity integer NOT NULL CHECK (quantity BETWEEN 1 AND 50),
    lane text NOT NULL CHECK (lane IN ('north', 'south'))
);
