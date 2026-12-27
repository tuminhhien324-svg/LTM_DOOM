-- =====================================================================
-- DO AN CUOI KY MON LAP TRINH MANG (DE LE) - SQL SERVER (SSMS)
-- Chay script nay trong SQL Server Management Studio (SSMS) truoc khi chay app.
-- =====================================================================

IF DB_ID(N'LTM_DeLe_DB') IS NULL
BEGIN
    CREATE DATABASE LTM_DeLe_DB COLLATE Vietnamese_CI_AS;
END
GO

USE LTM_DeLe_DB;
GO

-- 1. Phien chay demo (dung chung cho ca 6 bai)
IF OBJECT_ID(N'dbo.DEMO_SESSIONS', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.DEMO_SESSIONS (
        id          BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        topic_no    INT                  NOT NULL CHECK (topic_no BETWEEN 1 AND 6),
        topic_name  NVARCHAR(120)        NOT NULL,
        run_by      NVARCHAR(100)        NOT NULL DEFAULT N'Web User',
        mode        VARCHAR(20)          NOT NULL DEFAULT 'WEB',
        status      VARCHAR(20)          NOT NULL DEFAULT 'DONE',
        started_at  DATETIME2(3)         NOT NULL DEFAULT SYSUTCDATETIME(),
        ended_at    DATETIME2(3)         NULL,
        note        NVARCHAR(500)        NULL
    );
    CREATE INDEX IX_DEMO_SESSIONS_TOPIC_TIME ON dbo.DEMO_SESSIONS(topic_no, started_at DESC);
END
GO

-- 2. Ket qua do I/O (Bai 1: FileInputStream vs FileReader, Bai 2: Raw vs Buffered)
IF OBJECT_ID(N'dbo.IO_BENCHMARK_LOGS', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.IO_BENCHMARK_LOGS (
        id                BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        session_id        BIGINT               NOT NULL,
        stream_type       VARCHAR(40)          NOT NULL,
        file_name         NVARCHAR(255)        NOT NULL,
        file_size_bytes   BIGINT               NOT NULL,
        buffer_size_bytes INT                  NOT NULL DEFAULT 0,
        charset_name      VARCHAR(30)          NULL,
        duration_ms       DECIMAL(18,3)        NOT NULL,
        speed_mb_s        DECIMAL(18,3)        NOT NULL,
        integrity_ok      BIT                  NOT NULL DEFAULT 1,
        created_at        DATETIME2(3)         NOT NULL DEFAULT SYSUTCDATETIME(),
        CONSTRAINT FK_IO_BENCH_SESSION FOREIGN KEY (session_id)
            REFERENCES dbo.DEMO_SESSIONS(id) ON DELETE CASCADE
    );
    CREATE INDEX IX_IO_BENCH_SESSION ON dbo.IO_BENCHMARK_LOGS(session_id);
END
GO

-- 3. Nhat ky TCP Socket (Bai 3: ThreadPool Reverse, Bai 4: Basic Received OK)
IF OBJECT_ID(N'dbo.TCP_MESSAGES', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.TCP_MESSAGES (
        id              BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        session_id      BIGINT               NOT NULL,
        server_mode     VARCHAR(30)          NOT NULL,
        client_id       NVARCHAR(50)         NOT NULL,
        thread_name     NVARCHAR(100)        NULL,
        remote_endpoint VARCHAR(100)         NULL,
        request_text    NVARCHAR(MAX)        NOT NULL,
        response_text   NVARCHAR(MAX)        NOT NULL,
        latency_ms      DECIMAL(18,3)        NOT NULL DEFAULT 0,
        created_at      DATETIME2(3)         NOT NULL DEFAULT SYSUTCDATETIME(),
        CONSTRAINT FK_TCP_MSG_SESSION FOREIGN KEY (session_id)
            REFERENCES dbo.DEMO_SESSIONS(id) ON DELETE CASCADE
    );
    CREATE INDEX IX_TCP_MSG_SESSION ON dbo.TCP_MESSAGES(session_id);
END
GO

-- 4. Nhat ky UDP Ping/Pong & netstat (Bai 5)
IF OBJECT_ID(N'dbo.UDP_PING_LOGS', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.UDP_PING_LOGS (
        id               BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        session_id       BIGINT               NOT NULL,
        target_ip        VARCHAR(64)          NOT NULL,
        target_port      INT                  NOT NULL,
        payload_sent     NVARCHAR(255)        NOT NULL,
        payload_received NVARCHAR(255)        NULL,
        rtt_ms           DECIMAL(18,3)        NOT NULL DEFAULT 0,
        status           VARCHAR(20)          NOT NULL,
        netstat_snapshot NVARCHAR(MAX)        NULL,
        created_at       DATETIME2(3)         NOT NULL DEFAULT SYSUTCDATETIME(),
        CONSTRAINT FK_UDP_LOG_SESSION FOREIGN KEY (session_id)
            REFERENCES dbo.DEMO_SESSIONS(id) ON DELETE CASCADE
    );
    CREATE INDEX IX_UDP_LOG_SESSION ON dbo.UDP_PING_LOGS(session_id);
END
GO

-- 5. Nhat ky truy vet RMI (Bai 6: Client -> Stub -> Registry -> Skeleton -> Server)
IF OBJECT_ID(N'dbo.RMI_TRACE_LOGS', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.RMI_TRACE_LOGS (
        id           BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        session_id   BIGINT               NOT NULL,
        method_name  VARCHAR(100)         NOT NULL,
        input_arg    NVARCHAR(500)        NULL,
        output_value NVARCHAR(500)        NULL,
        step_order   INT                  NOT NULL,
        component    VARCHAR(30)          NOT NULL,
        message      NVARCHAR(500)        NOT NULL,
        timestamp_ns BIGINT               NOT NULL,
        created_at   DATETIME2(3)         NOT NULL DEFAULT SYSUTCDATETIME(),
        CONSTRAINT FK_RMI_TRACE_SESSION FOREIGN KEY (session_id)
            REFERENCES dbo.DEMO_SESSIONS(id) ON DELETE CASCADE
    );
    CREATE INDEX IX_RMI_TRACE_SESSION ON dbo.RMI_TRACE_LOGS(session_id, step_order);
END
GO

-- 6. Cau hinh ung dung
IF OBJECT_ID(N'dbo.APP_SETTINGS', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.APP_SETTINGS (
        setting_key   VARCHAR(100)  NOT NULL PRIMARY KEY,
        setting_value NVARCHAR(500) NOT NULL,
        description   NVARCHAR(255) NULL,
        updated_at    DATETIME2(3)  NOT NULL DEFAULT SYSUTCDATETIME()
    );
END
GO

MERGE dbo.APP_SETTINGS AS target
USING (VALUES
    ('tcp.basic.port',     N'5000',  N'Cong TCP Socket co ban (Bai 4)'),
    ('tcp.pool.port',      N'5001',  N'Cong TCP ThreadPool dao nguoc chuoi (Bai 3)'),
    ('tcp.pool.size',      N'5',     N'So thread toi da trong ThreadPool (Bai 3)'),
    ('udp.port',           N'6000',  N'Cong UDP Ping/Pong (Bai 5)'),
    ('rmi.registry.port',  N'1099',  N'Cong RMI Registry (Bai 6)'),
    ('rmi.object.port',    N'1100',  N'Cong export doi tuong RMI co dinh (Bai 6)'),
    ('io.default.buffer',  N'8192',  N'Kich thuoc buffer mac dinh (byte) cho Bai 2')
) AS source (setting_key, setting_value, description)
ON (target.setting_key = source.setting_key)
WHEN NOT MATCHED THEN
    INSERT (setting_key, setting_value, description)
    VALUES (source.setting_key, source.setting_value, source.description);
GO

PRINT N'Khoi tao LTM_DeLe_DB thanh cong!';
GO
