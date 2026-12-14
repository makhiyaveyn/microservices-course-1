create table song(
    id BIGINT PRIMARY KEY,
    album VARCHAR(100) NOT NULL,
    artist VARCHAR(100) NOT NULL,
    duration VARCHAR(5) NOT NULL,
    name VARCHAR(100) NOT NULL,
    year INT NOT NULL
);