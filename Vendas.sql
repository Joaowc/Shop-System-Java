create database shop;

CREATE TABLE produtos (
id INT AUTO_INCREMENT PRIMARY KEY,
nome VARCHAR(100) NOT NULL,
preco DECIMAL(10,2) NOT NULL,
estoque INT
);

CREATE TABLE clientes (
id INT AUTO_INCREMENT PRIMARY KEY,
nome VARCHAR(100) NOT NULL,
email VARCHAR(100) NOT NULL,
senha VARCHAR(50) NOT NULL
);

CREATE TABLE funcionarios (
id INT AUTO_INCREMENT PRIMARY KEY,
nome VARCHAR(100) NOT NULL,
email VARCHAR(100) NOT NULL,
senha VARCHAR(50) NOT NULL
);

CREATE TABLE vendas (

    id INT AUTO_INCREMENT PRIMARY KEY,

    cliente_id INT,

    data_venda DATETIME DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (cliente_id) REFERENCES clientes(id)

);

 
CREATE TABLE venda_produtos (

    id INT AUTO_INCREMENT PRIMARY KEY,

    venda_id INT,

    produto_id INT,

    quantidade INT,

    FOREIGN KEY (venda_id) REFERENCES vendas(id),

    FOREIGN KEY (produto_id) REFERENCES produtos(id)

);

 

select * from clientes;
select * from funcionarios;
select * from produtos;
select * from venda_produtos;
select * from vendas;