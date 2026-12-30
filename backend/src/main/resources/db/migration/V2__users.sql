-- Usuarios (docs/07-diseno-etapa1.md sección 8, docs/08-api-sincronizacion.md sección 2).
-- Todos tienen PIN para elegirse en la tablet; solo el dueño tiene usuario y contraseña
-- para entrar a administración. Contraseñas y PIN se guardan solo como hash (bcrypt).

CREATE TABLE users (
    id            uuid         PRIMARY KEY,
    name          varchar(60)  NOT NULL,
    role          varchar(10)  NOT NULL CHECK (role IN ('OWNER', 'CASHIER')),
    username      varchar(30)  UNIQUE,
    password_hash varchar(100),
    pin_hash      varchar(100) NOT NULL,
    active        boolean      NOT NULL,
    created_at    timestamptz  NOT NULL,
    updated_at    timestamptz  NOT NULL,
    CONSTRAINT owner_has_login CHECK (role <> 'OWNER' OR (username IS NOT NULL AND password_hash IS NOT NULL))
);
