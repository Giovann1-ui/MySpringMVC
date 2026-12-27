-- marche avec PostgreSQL et MySQL (SERIAL existe dans les deux)
CREATE DATABASE myspringmvc;
\c myspringmvc;

CREATE TABLE personne (
    id SERIAL PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100)
);

INSERT INTO personne (nom, prenom) VALUES ('Doe', 'John'), ('Rakoto', 'Jean');
