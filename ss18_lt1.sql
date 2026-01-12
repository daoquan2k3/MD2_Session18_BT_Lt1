CREATE TABLE product (
    id SERIAL PRIMARY KEY ,
    name VARCHAR(255) NOT NULL ,
    price DECIMAL(10, 2) NOT NULL
);

CREATE TABLE customer (
    id SERIAL PRIMARY KEY ,
    name VARCHAR(255) NOT NULL ,
    email VARCHAR(255) UNIQUE
);

CREATE TABLE orders (
    id SERIAL PRIMARY KEY ,
    customer_id INT REFERENCES customer(id),
    order_date DATE NOT NULL ,
    total_amount DECIMAL(10, 2) NOT NULL
);

CREATE OR REPLACE PROCEDURE add_product(
    p_name VARCHAR,
    p_price DECIMAL
)
    LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO product (name, price) VALUES (p_name, p_price);
END;
$$;

CREATE OR REPLACE PROCEDURE update_customer(
    p_id INT,
    p_name VARCHAR,
    p_email VARCHAR
)
    LANGUAGE plpgsql
AS $$
BEGIN
    UPDATE customer
    SET name = p_name,
        email = p_email
    WHERE id = p_id;
END;
$$;
CREATE OR REPLACE PROCEDURE create_order(
    p_customer_id INT,
    p_order_date DATE,
    p_total_amount DECIMAL
)
    LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO orders (customer_id, order_date, total_amount)
    VALUES (p_customer_id, p_order_date, p_total_amount);
END;
$$;

CREATE OR REPLACE PROCEDURE list_all_orders(p_cursor INOUT REFCURSOR)
    LANGUAGE plpgsql
AS $$
BEGIN
    OPEN p_cursor FOR
        SELECT o.id, c.name AS customer_name, o.order_date, o.total_amount
        FROM orders o
                 JOIN customer c ON o.customer_id = c.id
        ORDER BY o.id;
END;
$$;

CREATE OR REPLACE PROCEDURE find_orders_by_customer(
    p_cursor INOUT REFCURSOR,
    p_customer_name VARCHAR
)
    LANGUAGE plpgsql
AS $$
BEGIN
    OPEN p_cursor FOR
        SELECT o.id, c.name AS customer_name, o.order_date, o.total_amount
        FROM orders o
                 JOIN customer c ON o.customer_id = c.id
        WHERE c.name ILIKE '%' || p_customer_name || '%'
        ORDER BY o.order_date DESC;
END;
$$;
