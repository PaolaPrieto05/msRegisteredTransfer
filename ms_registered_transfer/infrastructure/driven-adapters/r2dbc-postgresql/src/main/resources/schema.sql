CREATE TABLE IF NOT EXISTS cuenta (
    numero            VARCHAR(20) PRIMARY KEY,
    titular_documento VARCHAR(30) NOT NULL,
    tipo              VARCHAR(30) NOT NULL,
    estado            VARCHAR(20) NOT NULL,
    saldo_disponible  BIGINT      NOT NULL CHECK (saldo_disponible >= 0),
    exenta_gmf        BOOLEAN     NOT NULL
);

CREATE TABLE IF NOT EXISTS cuenta_inscrita (
    id                     VARCHAR(20) PRIMARY KEY,
    cuenta_origen          VARCHAR(20) NOT NULL REFERENCES cuenta (numero),
    banco_destino          VARCHAR(10) NOT NULL,
    numero_destino         VARCHAR(30) NOT NULL,
    tipo_destino           VARCHAR(30) NOT NULL,
    documento_beneficiario VARCHAR(30) NOT NULL,
    estado                 VARCHAR(20) NOT NULL,
    inscrita_utc           TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS transferencia (
    id              VARCHAR(40) PRIMARY KEY,
    cuenta_origen   VARCHAR(20) NOT NULL REFERENCES cuenta (numero),
    inscripcion_id  VARCHAR(20) NOT NULL REFERENCES cuenta_inscrita (id),
    valor           BIGINT      NOT NULL CHECK (valor > 0),
    gmf             BIGINT      NOT NULL CHECK (gmf >= 0),
    estado          VARCHAR(20) NOT NULL,
    referencia_rci  UUID,
    creada_utc      TIMESTAMPTZ NOT NULL,
    descripcion     VARCHAR(40),
    idempotency_key UUID        NOT NULL UNIQUE
);

CREATE INDEX IF NOT EXISTS idx_transferencia_cuenta_fecha ON transferencia (cuenta_origen, creada_utc);