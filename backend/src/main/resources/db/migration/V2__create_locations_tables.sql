CREATE TABLE countries (
                           id BIGSERIAL PRIMARY KEY,
                           name VARCHAR(100) NOT NULL UNIQUE,
                           code VARCHAR(10) NOT NULL UNIQUE
);

CREATE TABLE cities (
                        id BIGSERIAL PRIMARY KEY,
                        name VARCHAR(100) NOT NULL,
                        country_id BIGINT NOT NULL REFERENCES countries(id) ON DELETE CASCADE,
                        UNIQUE (name, country_id)
);
 -- examples
INSERT INTO countries (name, code) VALUES
                                       ('Bosnia and Herzegovina', 'BA'),
                                       ('Croatia', 'HR'),
                                       ('Serbia', 'RS'),
                                       ('Montenegro', 'ME');

INSERT INTO cities (name, country_id) VALUES
                                          ('Sarajevo', (SELECT id FROM countries WHERE code = 'BA')),
                                          ('Banja Luka', (SELECT id FROM countries WHERE code = 'BA')),
                                          ('Tuzla', (SELECT id FROM countries WHERE code = 'BA')),
                                          ('Mostar', (SELECT id FROM countries WHERE code = 'BA')),
                                          ('Zenica', (SELECT id FROM countries WHERE code = 'BA')),
                                          ('Zagreb', (SELECT id FROM countries WHERE code = 'HR')),
                                          ('Split', (SELECT id FROM countries WHERE code = 'HR')),
                                          ('Belgrade', (SELECT id FROM countries WHERE code = 'RS')),
                                          ('Novi Sad', (SELECT id FROM countries WHERE code = 'RS')),
                                          ('Podgorica', (SELECT id FROM countries WHERE code = 'ME'));