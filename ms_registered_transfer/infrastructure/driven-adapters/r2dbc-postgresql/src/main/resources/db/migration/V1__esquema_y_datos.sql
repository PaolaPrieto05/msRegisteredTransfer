CREATE TABLE cuenta (
    numero            VARCHAR(20) PRIMARY KEY,
    titular_documento VARCHAR(30) NOT NULL,
    tipo              VARCHAR(30) NOT NULL,
    estado            VARCHAR(20) NOT NULL,
    saldo_disponible  BIGINT      NOT NULL CHECK (saldo_disponible >= 0),
    exenta_gmf        BOOLEAN     NOT NULL
);

CREATE TABLE cuenta_inscrita (
    id                     VARCHAR(20) PRIMARY KEY,
    cuenta_origen          VARCHAR(20) NOT NULL REFERENCES cuenta (numero),
    banco_destino          VARCHAR(10) NOT NULL,
    numero_destino         VARCHAR(30) NOT NULL,
    tipo_destino           VARCHAR(30) NOT NULL,
    documento_beneficiario VARCHAR(30) NOT NULL,
    estado                 VARCHAR(20) NOT NULL,
    inscrita_utc           TIMESTAMPTZ NOT NULL
);

CREATE TABLE transferencia (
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

CREATE INDEX idx_transferencia_cuenta_fecha ON transferencia (cuenta_origen, creada_utc);

-- Datos de ejemplo (enunciado 4.1). Los saldos son los iniciales del enunciado.
INSERT INTO cuenta (numero, titular_documento, tipo, estado, saldo_disponible, exenta_gmf) VALUES
('0012-3345-8810', '1094881234', 'AHORROS',               'ACTIVA',     2450000,    TRUE),
('0012-3345-9021', '1094881234', 'CORRIENTE',             'ACTIVA',     31200000,   FALSE),
('0012-7781-0045', '41950327',   'AHORROS',               'ACTIVA',     18950000,   TRUE),
('0012-5502-3317', '1030556789', 'AHORROS',               'BLOQUEADA',  900000,     TRUE),
('0012-9001-4471', '900456321',  'CORRIENTE_EMPRESARIAL', 'ACTIVA',     1250000000, FALSE),
('0012-6620-1188', '52733901',   'AHORROS',               'ACTIVA',     95000,      FALSE);

INSERT INTO cuenta_inscrita (id, cuenta_origen, banco_destino, numero_destino, tipo_destino, documento_beneficiario, estado, inscrita_utc) VALUES
('INS-01', '0012-3345-8810', '0051', '4402187733', 'AHORROS',   '80123456',  'ACTIVA',     '2026-10-01T00:00:00Z'),
('INS-02', '0012-3345-9021', '0007', '7710022345', 'CORRIENTE', '830112233', 'ACTIVA',     '2026-10-01T00:00:00Z'),
('INS-03', '0012-7781-0045', '0023', '0098776512', 'AHORROS',   '41950327',  'ACTIVA',     '2026-10-01T00:00:00Z'),
('INS-04', '0012-9001-4471', '0051', '4402190011', 'AHORROS',   '1017223344', 'ACTIVA',    '2026-10-01T00:00:00Z'),
('INS-05', '0012-6620-1188', '0007', '7710099871', 'AHORROS',   '52001122',  'PENDIENTE',  '2026-10-01T00:00:00Z'),
('INS-06', '0012-3345-8810', '0023', '0098001234', 'AHORROS',   '39555777',  'ACTIVA',     '2026-10-01T00:00:00Z');

INSERT INTO transferencia (id, cuenta_origen, inscripcion_id, valor, gmf, estado, referencia_rci, creada_utc, descripcion, idempotency_key) VALUES
('T-1001', '0012-7781-0045', 'INS-03', 9000000,  0,    'APROBADA',        NULL, '2026-11-03T15:12:00Z', NULL, '00000000-0000-0000-0000-000000001001'),
('T-1002', '0012-7781-0045', 'INS-03', 8900000,  0,    'APROBADA',        NULL, '2026-11-12T21:40:00Z', NULL, '00000000-0000-0000-0000-000000001002'),
('T-1003', '0012-3345-9021', 'INS-02', 12000000, 48000, 'APROBADA',        NULL, '2026-11-19T13:05:00Z', NULL, '00000000-0000-0000-0000-000000001003'),
('T-1004', '0012-3345-8810', 'INS-01', 6500000,  0,    'EN_VERIFICACION', NULL, '2026-11-19T14:31:00Z', NULL, '00000000-0000-0000-0000-000000001004'),
('T-1005', '0012-3345-8810', 'INS-06', 300000,   0,    'RECHAZADA',       NULL, '2026-11-19T04:50:00Z', NULL, '00000000-0000-0000-0000-000000001005'),
('T-1006', '0012-3345-9021', 'INS-02', 1000000,  4000, 'APROBADA',        NULL, '2026-11-19T03:40:00Z', NULL, '00000000-0000-0000-0000-000000001006'),
('T-1007', '0012-9001-4471', 'INS-04', 2350000,  9400, 'APROBADA',        NULL, '2026-11-15T17:02:00Z', NULL, '00000000-0000-0000-0000-000000001007'),
('T-1008', '0012-3345-8810', 'INS-01', 150000,   0,    'RECHAZADA',       NULL, '2026-11-17T19:20:00Z', NULL, '00000000-0000-0000-0000-000000001008');