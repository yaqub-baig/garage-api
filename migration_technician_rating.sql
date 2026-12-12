-- ============================================
-- Technician ratings: a customer rates each technician who worked on a work order,
-- in the same request as the garage rating (POST /ratings, PUT /ratings/{id}).
-- ============================================
-- Hibernate ddl-auto=update creates this automatically; run this script on
-- environments where schema changes are applied by hand.
-- Rows are owned by garage_rating: deleting a garage rating deletes its technician ratings.

CREATE TABLE technician_rating (
    id INT NOT NULL AUTO_INCREMENT,
    garage_rating_id INT NOT NULL,
    technician_id INT NOT NULL,
    work_order_id INT NOT NULL,
    customer_id INT NOT NULL,
    rating INT NOT NULL,              -- 1..5
    comment VARCHAR(1000),
    created_at DATETIME(6),
    updated_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_technician_rating_work_order_technician UNIQUE (work_order_id, technician_id),
    CONSTRAINT fk_technician_rating_garage_rating FOREIGN KEY (garage_rating_id) REFERENCES garage_rating(id) ON DELETE CASCADE,
    CONSTRAINT fk_technician_rating_technician FOREIGN KEY (technician_id) REFERENCES technician(id),
    CONSTRAINT fk_technician_rating_work_order FOREIGN KEY (work_order_id) REFERENCES work_order(id)
);

CREATE INDEX idx_technician_rating_technician ON technician_rating (technician_id);
