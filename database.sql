CREATE DATABASE ComputerStore;
GO

USE ComputerStore;
GO

CREATE TABLE components (
    id INT PRIMARY KEY IDENTITY(1,1),
    name NVARCHAR(100) NOT NULL,
    category NVARCHAR(50) NOT NULL,
    manufacturer NVARCHAR(50) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL
);
GO

INSERT INTO components
(name, category, manufacturer, price, quantity)
VALUES
('Ryzen 5 5600', 'CPU', 'AMD', 199.99, 15),
('RTX 4060', 'GPU', 'NVIDIA', 599.99, 5),
('Kingston 16GB', 'RAM', 'Kingston', 69.99, 20),
('Samsung 1TB SSD', 'SSD', 'Samsung', 149.99, 8),
('Core i5-12400F', 'CPU', 'Intel', 249.99, 12);
GO

SELECT * FROM components;
GO