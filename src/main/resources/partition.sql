DO $$
DECLARE
    partition_exists BOOLEAN;
BEGIN
    -- Process for nms_alarms
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_alarms'
    ) THEN
        -- Check if the table is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_alarms';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_alarms_temp AS
            SELECT * FROM public.nms_alarms;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_alarms;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_alarms
            (
                tagno numeric(38,2) NOT NULL,
                ack_flg smallint,
                alarm_count numeric(38,0),
                alarm_desc character varying(255),
                alarm_id smallint,
                clearing_date_time timestamp(6) without time zone,
                fault_status smallint,
                nekey character varying(255),
                node_key integer,
                notify smallint,
                rdt_close_remark character varying(255),
                rdt_flag smallint,
                rdt_remadial_action character varying(255),
                receiving_date_time timestamp(6) without time zone,
                remark character varying(255),
                severity smallint,
                suppression smallint,
                trap_oid character varying(255),
                line_id integer,
                location_code character varying(255),
                ne_type smallint,
                node_id integer,
                CONSTRAINT nms_alarms_pkey PRIMARY KEY (tagno),
                CONSTRAINT fk5ams1eo3namt70k0g1gfsl95 FOREIGN KEY (nekey)
                    REFERENCES public.nms_ne_detail (nekey) MATCH SIMPLE
                    ON UPDATE NO ACTION
                    ON DELETE NO ACTION,
                CONSTRAINT fka79kxtpc13c3bduueic5btdxi FOREIGN KEY (line_id, location_code)
                    REFERENCES public.nms_location_data (line_id, location_code) MATCH SIMPLE
                    ON UPDATE NO ACTION
                    ON DELETE NO ACTION,
                CONSTRAINT fkfennk4b1d8wd5xa04qtllhobj FOREIGN KEY (node_id)
                    REFERENCES public.node_definition (node_key) MATCH SIMPLE
                    ON UPDATE NO ACTION
                    ON DELETE NO ACTION,
                CONSTRAINT fkqkxc1i3ne5oq2ghy3gdc26unt FOREIGN KEY (ne_type)
                    REFERENCES public.nms_ne_types (ne_type) MATCH SIMPLE
                    ON UPDATE NO ACTION
                    ON DELETE NO ACTION
            ) PARTITION BY HASH (tagno);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_alarms_partition%s PARTITION OF public.nms_alarms FOR VALUES WITH (MODULUS 9, REMAINDER %s);',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_alarms
            SELECT * FROM nms_alarms_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_alarms_temp;

            RAISE NOTICE 'Partitioning applied to nms_alarms successfully.';
        ELSE
            RAISE NOTICE 'Table nms_alarms is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_alarms does not exist.';
    END IF;

    -- Process for nms_snmp_ifadminstatus
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_ifadminstatus'
    ) THEN
        -- Check if the table is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_ifadminstatus';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_ifadminstatus_temp AS
            SELECT * FROM public.nms_snmp_ifadminstatus;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_ifadminstatus;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_ifadminstatus
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255) NOT NULL,
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_ifadminstatus_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_ifadminstatus_partition%s PARTITION OF public.nms_snmp_ifadminstatus FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_ifadminstatus
            SELECT * FROM nms_snmp_ifadminstatus_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_ifadminstatus_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_ifadminstatus successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_ifadminstatus is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_ifadminstatus does not exist.';
    END IF;

    -- Process for nms_snmp_ifdescr
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_ifdescr'
    ) THEN
        -- Check if nms_snmp_ifdescr is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_ifdescr';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_ifdescr_temp AS
            SELECT * FROM public.nms_snmp_ifdescr;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_ifdescr;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_ifdescr
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_ifdescr_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_ifdescr_partition%s PARTITION OF public.nms_snmp_ifdescr FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_ifdescr
            SELECT * FROM nms_snmp_ifdescr_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_ifdescr_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_ifdescr successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_ifdescr is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_ifdescr does not exist.';
    END IF;

    -- Process for nms_snmp_iferrors
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_iferrors'
    ) THEN
        -- Check if nms_snmp_iferrors is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_iferrors';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_iferrors_temp AS
            SELECT * FROM public.nms_snmp_iferrors;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_iferrors;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_iferrors
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_iferrors_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_iferrors_partition%s PARTITION OF public.nms_snmp_iferrors FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_iferrors
            SELECT * FROM nms_snmp_iferrors_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_iferrors_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_iferrors successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_iferrors is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_iferrors does not exist.';
    END IF;

    -- Process for nms_snmp_ifindex
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_ifindex'
    ) THEN
        -- Check if nms_snmp_ifindex is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_ifindex';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_ifindex_temp AS
            SELECT * FROM public.nms_snmp_ifindex;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_ifindex;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_ifindex
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_ifindex_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_ifindex_partition%s PARTITION OF public.nms_snmp_ifindex FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_ifindex
            SELECT * FROM nms_snmp_ifindex_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_ifindex_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_ifindex successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_ifindex is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_ifindex does not exist.';
    END IF;

    -- Process for nms_snmp_ifindiscards
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_ifindiscards'
    ) THEN
        -- Check if nms_snmp_ifindiscards is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_ifindiscards';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_ifindiscards_temp AS
            SELECT * FROM public.nms_snmp_ifindiscards;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_ifindiscards;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_ifindiscards
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_ifindiscards_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_ifindiscards_partition%s PARTITION OF public.nms_snmp_ifindiscards FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_ifindiscards
            SELECT * FROM nms_snmp_ifindiscards_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_ifindiscards_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_ifindiscards successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_ifindiscards is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_ifindiscards does not exist.';
    END IF;

    -- Process for nms_snmp_ifinnucastpkts
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_ifinnucastpkts'
    ) THEN
        -- Check if nms_snmp_ifinnucastpkts is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_ifinnucastpkts';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_ifinnucastpkts_temp AS
            SELECT * FROM public.nms_snmp_ifinnucastpkts;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_ifinnucastpkts;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_ifinnucastpkts
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_ifinnucastpkts_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_ifinnucastpkts_partition%s PARTITION OF public.nms_snmp_ifinnucastpkts FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_ifinnucastpkts
            SELECT * FROM nms_snmp_ifinnucastpkts_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_ifinnucastpkts_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_ifinnucastpkts successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_ifinnucastpkts is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_ifinnucastpkts does not exist.';
    END IF;

    -- Process for nms_snmp_ifinucastpkts
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_ifinucastpkts'
    ) THEN
        -- Check if nms_snmp_ifinucastpkts is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_ifinucastpkts';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_ifinucastpkts_temp AS
            SELECT * FROM public.nms_snmp_ifinucastpkts;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_ifinucastpkts;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_ifinucastpkts
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_ifinucastpkts_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_ifinucastpkts_partition%s PARTITION OF public.nms_snmp_ifinucastpkts FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_ifinucastpkts
            SELECT * FROM nms_snmp_ifinucastpkts_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_ifinucastpkts_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_ifinucastpkts successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_ifinucastpkts is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_ifinucastpkts does not exist.';
    END IF;

    -- Process for nms_snmp_ifinunknownprotos
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_ifinunknownprotos'
    ) THEN
        -- Check if nms_snmp_ifinunknownprotos is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_ifinunknownprotos';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_ifinunknownprotos_temp AS
            SELECT * FROM public.nms_snmp_ifinunknownprotos;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_ifinunknownprotos;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_ifinunknownprotos
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_ifinunknownprotos_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_ifinunknownprotos_partition%s PARTITION OF public.nms_snmp_ifinunknownprotos FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_ifinunknownprotos
            SELECT * FROM nms_snmp_ifinunknownprotos_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_ifinunknownprotos_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_ifinunknownprotos successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_ifinunknownprotos is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_ifinunknownprotos does not exist.';
    END IF;

    -- Process for nms_snmp_iflastchange
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_iflastchange'
    ) THEN
        -- Check if nms_snmp_iflastchange is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_iflastchange';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_iflastchange_temp AS
            SELECT * FROM public.nms_snmp_iflastchange;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_iflastchange;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_iflastchange
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_iflastchange_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_iflastchange_partition%s PARTITION OF public.nms_snmp_iflastchange FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_iflastchange
            SELECT * FROM nms_snmp_iflastchange_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_iflastchange_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_iflastchange successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_iflastchange is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_iflastchange does not exist.';
    END IF;

    -- Process for nms_snmp_ifinoctets
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_ifinoctets'
    ) THEN
        -- Check if nms_snmp_ifinoctets is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_ifinoctets';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_ifinoctets_temp AS
            SELECT * FROM public.nms_snmp_ifinoctets;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_ifinoctets;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_ifinoctets
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_ifinoctets_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_ifinoctets_partition%s PARTITION OF public.nms_snmp_ifinoctets FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_ifinoctets
            SELECT * FROM nms_snmp_ifinoctets_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_ifinoctets_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_ifinoctets successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_ifinoctets is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_ifinoctets does not exist.';
    END IF;

    -- Process for nms_snmp_ifmtu
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_ifmtu'
    ) THEN
        -- Check if nms_snmp_ifmtu is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_ifmtu';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_ifmtu_temp AS
            SELECT * FROM public.nms_snmp_ifmtu;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_ifmtu;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_ifmtu
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_ifmtu_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_ifmtu_partition%s PARTITION OF public.nms_snmp_ifmtu FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_ifmtu
            SELECT * FROM nms_snmp_ifmtu_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_ifmtu_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_ifmtu successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_ifmtu is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_ifmtu does not exist.';
    END IF;

    -- Process for nms_snmp_ifoper_status
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_ifoper_status'
    ) THEN
        -- Check if nms_snmp_ifoper_status is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_ifoper_status';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_ifoper_status_temp AS
            SELECT * FROM public.nms_snmp_ifoper_status;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_ifoper_status;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_ifoper_status
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_ifoper_status_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_ifoper_status_partition%s PARTITION OF public.nms_snmp_ifoper_status FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_ifoper_status
            SELECT * FROM nms_snmp_ifoper_status_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_ifoper_status_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_ifoper_status successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_ifoper_status is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_ifoper_status does not exist.';
    END IF;

    -- Process for nms_snmp_ifoutdiscards
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_ifoutdiscards'
    ) THEN
        -- Check if nms_snmp_ifoutdiscards is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_ifoutdiscards';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_ifoutdiscards_temp AS
            SELECT * FROM public.nms_snmp_ifoutdiscards;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_ifoutdiscards;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_ifoutdiscards
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_ifoutdiscards_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_ifoutdiscards_partition%s PARTITION OF public.nms_snmp_ifoutdiscards FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_ifoutdiscards
            SELECT * FROM nms_snmp_ifoutdiscards_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_ifoutdiscards_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_ifoutdiscards successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_ifoutdiscards is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_ifoutdiscards does not exist.';
    END IF;

    -- Process for nms_snmp_ifouterrors
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_ifouterrors'
    ) THEN
        -- Check if nms_snmp_ifouterrors is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_ifouterrors';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_ifouterrors_temp AS
            SELECT * FROM public.nms_snmp_ifouterrors;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_ifouterrors;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_ifouterrors
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_ifouterrors_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_ifouterrors_partition%s PARTITION OF public.nms_snmp_ifouterrors FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_ifouterrors
            SELECT * FROM nms_snmp_ifouterrors_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_ifouterrors_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_ifouterrors successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_ifouterrors is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_ifouterrors does not exist.';
    END IF;

    -- Process for nms_snmp_ifoutnucastpkts
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_ifoutnucastpkts'
    ) THEN
        -- Check if nms_snmp_ifoutnucastpkts is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_ifoutnucastpkts';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_ifoutnucastpkts_temp AS
            SELECT * FROM public.nms_snmp_ifoutnucastpkts;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_ifoutnucastpkts;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_ifoutnucastpkts
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_ifoutnucastpkts_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_ifoutnucastpkts_partition%s PARTITION OF public.nms_snmp_ifoutnucastpkts FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_ifoutnucastpkts
            SELECT * FROM nms_snmp_ifoutnucastpkts_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_ifoutnucastpkts_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_ifoutnucastpkts successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_ifoutnucastpkts is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_ifoutnucastpkts does not exist.';
    END IF;

    -- Process for nms_snmp_ifoutoctets
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_ifoutoctets'
    ) THEN
        -- Check if nms_snmp_ifoutoctets is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_ifoutoctets';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_ifoutoctets_temp AS
            SELECT * FROM public.nms_snmp_ifoutoctets;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_ifoutoctets;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_ifoutoctets
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_ifoutoctets_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_ifoutoctets_partition%s PARTITION OF public.nms_snmp_ifoutoctets FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_ifoutoctets
            SELECT * FROM nms_snmp_ifoutoctets_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_ifoutoctets_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_ifoutoctets successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_ifoutoctets is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_ifoutoctets does not exist.';
    END IF;

    -- Process for nms_snmp_ifoutqlen
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_ifoutqlen'
    ) THEN
        -- Check if nms_snmp_ifoutqlen is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_ifoutqlen';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_ifoutqlen_temp AS
            SELECT * FROM public.nms_snmp_ifoutqlen;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_ifoutqlen;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_ifoutqlen
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_ifoutqlen_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_ifoutqlen_partition%s PARTITION OF public.nms_snmp_ifoutqlen FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_ifoutqlen
            SELECT * FROM nms_snmp_ifoutqlen_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_ifoutqlen_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_ifoutqlen successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_ifoutqlen is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_ifoutqlen does not exist.';
    END IF;

    -- Process for nms_snmp_ifoutucastpkts
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_ifoutucastpkts'
    ) THEN
        -- Check if nms_snmp_ifoutucastpkts is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_ifoutucastpkts';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_ifoutucastpkts_temp AS
            SELECT * FROM public.nms_snmp_ifoutucastpkts;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_ifoutucastpkts;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_ifoutucastpkts
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_ifoutucastpkts_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_ifoutucastpkts_partition%s PARTITION OF public.nms_snmp_ifoutucastpkts FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_ifoutucastpkts
            SELECT * FROM nms_snmp_ifoutucastpkts_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_ifoutucastpkts_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_ifoutucastpkts successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_ifoutucastpkts is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_ifoutucastpkts does not exist.';
    END IF;

    -- Process for nms_snmp_ifphysaddress
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_ifphysaddress'
    ) THEN
        -- Check if nms_snmp_ifphysaddress is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_ifphysaddress';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_ifphysaddress_temp AS
            SELECT * FROM public.nms_snmp_ifphysaddress;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_ifphysaddress;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_ifphysaddress
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_ifphysaddress_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_ifphysaddress_partition%s PARTITION OF public.nms_snmp_ifphysaddress FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_ifphysaddress
            SELECT * FROM nms_snmp_ifphysaddress_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_ifphysaddress_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_ifphysaddress successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_ifphysaddress is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_ifphysaddress does not exist.';
    END IF;

    -- Process for nms_snmp_ifspecific
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_ifspecific'
    ) THEN
        -- Check if nms_snmp_ifspecific is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_ifspecific';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_ifspecific_temp AS
            SELECT * FROM public.nms_snmp_ifspecific;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_ifspecific;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_ifspecific
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_ifspecific_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_ifspecific_partition%s PARTITION OF public.nms_snmp_ifspecific FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_ifspecific
            SELECT * FROM nms_snmp_ifspecific_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_ifspecific_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_ifspecific successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_ifspecific is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_ifspecific does not exist.';
    END IF;

    -- Process for nms_snmp_ifspeed
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_ifspeed'
    ) THEN
        -- Check if nms_snmp_ifspeed is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_ifspeed';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_ifspeed_temp AS
            SELECT * FROM public.nms_snmp_ifspeed;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_ifspeed;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_ifspeed
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_ifspeed_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_ifspeed_partition%s PARTITION OF public.nms_snmp_ifspeed FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_ifspeed
            SELECT * FROM nms_snmp_ifspeed_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_ifspeed_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_ifspeed successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_ifspeed is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_ifspeed does not exist.';
    END IF;

    -- Process for nms_snmp_iftype
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_iftype'
    ) THEN
        -- Check if nms_snmp_iftype is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_iftype';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_iftype_temp AS
            SELECT * FROM public.nms_snmp_iftype;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_iftype;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_iftype
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_iftype_pkey PRIMARY KEY (nekey, trap_oid, updated_on)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_iftype_partition%s PARTITION OF public.nms_snmp_iftype FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_iftype
            SELECT * FROM nms_snmp_iftype_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_snmp_iftype_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_iftype successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_iftype is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_iftype does not exist.';
    END IF;

    -- Process for nms_snmp_enterprise_data
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_snmp_enterprise_data'
    ) THEN
        -- Check if nms_snmp_enterprise_data is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_snmp_enterprise_data';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_snmp_enterprise_data_temp AS
            SELECT * FROM public.nms_snmp_enterprise_data;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_snmp_enterprise_data;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_snmp_enterprise_data
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255),
                updated_on timestamp(6) without time zone NOT NULL,
                param_name character varying(255),
                param_value character varying(255),
                CONSTRAINT nms_snmp_enterprise_data_pkey PRIMARY KEY (nekey, trap_oid)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_snmp_enterprise_data_partition%s PARTITION OF public.nms_snmp_enterprise_data FOR VALUES WITH (MODULUS 9, REMAINDER %s) TABLESPACE pg_default;',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_snmp_enterprise_data
                    SELECT
                        nekey,
                        trap_oid,
                        updated_on::timestamp,  -- Explicit cast to timestamp
                        param_name,
                        param_value
                    FROM nms_snmp_enterprise_data_temp;

                    -- Step 6: Drop the temporary table
                    DROP TABLE nms_snmp_enterprise_data_temp;

            RAISE NOTICE 'Partitioning applied to nms_snmp_enterprise_data successfully.';
        ELSE
            RAISE NOTICE 'Table nms_snmp_enterprise_data is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_snmp_enterprise_data does not exist.';
    END IF;

    -- Process for nms_perf_iftable
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_perf_iftable'
    ) THEN
        -- Check if the table is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_perf_iftable';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_perf_iftable_temp AS
            SELECT * FROM public.nms_perf_iftable;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_perf_iftable;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_perf_iftable
            (
                ifindex integer NOT NULL,
                nekey character varying(255) NOT NULL,
                ifadminstatus character varying(255),
                ifdescr character varying(255),
                ifindiscards character varying(255),
                ifinerrors character varying(255),
                ifinnucastpkts character varying(255),
                ifinoctets character varying(255),
                ifinucastpkts character varying(255),
                ifinunknownprotos character varying(255),
                iflastchange character varying(255),
                ifmtu character varying(255),
                ifoperstatus character varying(255),
                ifoutdiscards character varying(255),
                ifouterrors character varying(255),
                ifoutnucastpkts character varying(255),
                ifoutoctets character varying(255),
                ifoutqlen character varying(255),
                ifoutucastpkts character varying(255),
                ifphysaddress character varying(255),
                ifspecific character varying(255),
                ifspeed character varying(255),
                iftype character varying(255),
                portno character varying(255),
                portoccupied character varying(255),
                slotno character varying(255),
                updatedon timestamp(6) without time zone,
                CONSTRAINT nms_perf_iftable_pkey PRIMARY KEY (ifindex, nekey),
                CONSTRAINT fk6dwslfwwufnl1wwns6swh82mh FOREIGN KEY (nekey)
                    REFERENCES public.nms_ne_detail (nekey) MATCH SIMPLE
                    ON UPDATE NO ACTION
                    ON DELETE NO ACTION
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_perf_iftable_partition%s PARTITION OF public.nms_perf_iftable FOR VALUES WITH (MODULUS 9, REMAINDER %s);',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_perf_iftable
            SELECT * FROM nms_perf_iftable_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_perf_iftable_temp;

            RAISE NOTICE 'Partitioning applied to nms_perf_iftable successfully.';
        ELSE
            RAISE NOTICE 'Table nms_perf_iftable is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_perf_iftable does not exist.';
    END IF;

    -- Process for enterprise_param_template
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'enterprise_param_template'
    ) THEN
        -- Check if the table is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'enterprise_param_template';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE enterprise_param_template_temp AS
            SELECT * FROM public.enterprise_param_template;

            -- Step 2: Drop the existing table
            DROP TABLE public.enterprise_param_template;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.enterprise_param_template
            (
                nekey character varying(255) NOT NULL,
                template_name character varying(255) NOT NULL,
                updated_on timestamp(6) without time zone,
                ne_type smallint,
                CONSTRAINT enterprise_param_template_pkey PRIMARY KEY (nekey, template_name)
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.enterprise_param_template_partition%s PARTITION OF public.enterprise_param_template FOR VALUES WITH (MODULUS 9, REMAINDER %s);',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.enterprise_param_template
                SELECT
                  nekey,
                  template_name,
                  updated_on::timestamp,  -- Explicit cast to timestamp
                  ne_type
                FROM enterprise_param_template_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE enterprise_param_template_temp;

            RAISE NOTICE 'Partitioning applied to enterprise_param_template successfully.';
        ELSE
            RAISE NOTICE 'Table enterprise_param_template is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table enterprise_param_template does not exist.';
    END IF;

    -- Process for patch_version_status
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'patch_version_status'
    ) THEN
        -- Check if the table is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'patch_version_status';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE patch_version_status_temp AS
            SELECT * FROM public.patch_version_status;

            -- Step 2: Drop the existing table
            DROP TABLE public.patch_version_status;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.patch_version_status
            (
                node_id integer NOT NULL,
                patch_module_id character varying(255) NOT NULL,
                build_date_time timestamp(6) without time zone,
                checksum numeric(38,0),
                patch_name character varying(255),
                patch_size bigint,
                release_date_time timestamp(6) without time zone,
                remark character varying(255),
                updated_on timestamp(6) without time zone,
                version_no bigint,
                status character varying(255),
                upload_end_date timestamp(6) without time zone,
                upload_start_date timestamp(6) without time zone,
                nekey character varying(255) NOT NULL,
                CONSTRAINT patch_version_status_pkey PRIMARY KEY (nekey, patch_module_id),
                CONSTRAINT fk7kheoooi6s7bgnqirn0nkhxe7 FOREIGN KEY (node_id)
                    REFERENCES public.node_definition (node_key) MATCH SIMPLE
                    ON UPDATE NO ACTION
                    ON DELETE NO ACTION,
                CONSTRAINT fkqw9dwnlk691ijy88g7hhmbd5y FOREIGN KEY (nekey)
                    REFERENCES public.nms_ne_detail (nekey) MATCH SIMPLE
                    ON UPDATE NO ACTION
                    ON DELETE NO ACTION
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.patch_version_status_partition%s PARTITION OF public.patch_version_status FOR VALUES WITH (MODULUS 9, REMAINDER %s);',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.patch_version_status
            SELECT
             node_id::integer,
             patch_module_id,
             build_date_time::timestamp,
             checksum,
             patch_name,
             patch_size,
             release_date_time::timestamp,
             remark,
             updated_on::timestamp,
             version_no,
             status,
             upload_end_date::timestamp,
             upload_start_date::timestamp,
             nekey
            FROM patch_version_status_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE patch_version_status_temp;

            RAISE NOTICE 'Partitioning applied to patch_version_status successfully.';
        ELSE
            RAISE NOTICE 'Table patch_version_status is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table patch_version_status does not exist.';
    END IF;

    -- Process for nms_ne_snmp_config
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_ne_snmp_config'
    ) THEN
        -- Check if the table is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_ne_snmp_config';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_ne_snmp_config_temp AS
            SELECT * FROM public.nms_ne_snmp_config;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_ne_snmp_config;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_ne_snmp_config
            (
                nekey character varying(255) NOT NULL,
                profile_id smallint NOT NULL,
                updated_on timestamp(6) without time zone NOT NULL,
                CONSTRAINT nms_ne_snmp_config_pkey PRIMARY KEY (nekey, profile_id),
                CONSTRAINT fknwyc670ujprlydqgudjth4ken FOREIGN KEY (profile_id)
                    REFERENCES public.snmp_profile_template (profile_id) MATCH SIMPLE
                    ON UPDATE NO ACTION
                    ON DELETE NO ACTION
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_ne_snmp_config_partition%s PARTITION OF public.nms_ne_snmp_config FOR VALUES WITH (MODULUS 9, REMAINDER %s);',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_ne_snmp_config
            SELECT * FROM nms_ne_snmp_config_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_ne_snmp_config_temp;

            RAISE NOTICE 'Partitioning applied to nms_ne_snmp_config successfully.';
        ELSE
            RAISE NOTICE 'Table nms_ne_snmp_config is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_ne_snmp_config does not exist.';
    END IF;

    -- Process for nms_ne_cpu
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_ne_cpu'
    ) THEN
        -- Check if the table is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_ne_cpu';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_ne_cpu_temp AS
            SELECT * FROM public.nms_ne_cpu;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_ne_cpu;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_ne_cpu
            (
                trendkey character varying(255) NOT NULL,
                updatetime timestamp(6) without time zone NOT NULL,
                cpu_percentusage numeric(38,2) NOT NULL,
                hw_interrupt character varying(255),
                idle character varying(255),
                nice character varying(255),
                steal character varying(255),
                sw_interrupt character varying(255),
                system character varying(255),
                trendcount smallint NOT NULL,
                userspace character varying(255),
                wait character varying(255),
                nekey character varying(255) NOT NULL,
                node_key integer,
                CONSTRAINT nms_ne_cpu_pkey PRIMARY KEY (trendkey, updatetime),
                CONSTRAINT fk1m3d9cyn6ay7n46d7mifmf243 FOREIGN KEY (nekey)
                    REFERENCES public.nms_ne_detail (nekey) MATCH SIMPLE
                    ON UPDATE NO ACTION
                    ON DELETE NO ACTION,
                CONSTRAINT fkgl84g5vc40wy8levwb4envhgh FOREIGN KEY (node_key)
                    REFERENCES public.node_definition (node_key) MATCH SIMPLE
                    ON UPDATE NO ACTION
                    ON DELETE NO ACTION
            ) PARTITION BY HASH (trendkey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_ne_cpu_partition%s PARTITION OF public.nms_ne_cpu FOR VALUES WITH (MODULUS 9, REMAINDER %s);',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_ne_cpu
            SELECT * FROM nms_ne_cpu_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_ne_cpu_temp;

            RAISE NOTICE 'Partitioning applied to nms_ne_cpu successfully.';
        ELSE
            RAISE NOTICE 'Table nms_ne_cpu is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_ne_cpu does not exist.';
    END IF;

    -- Process for nms_ne_hdd
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_ne_hdd'
    ) THEN
        -- Check if the table is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_ne_hdd';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_ne_hdd_temp AS
            SELECT * FROM public.nms_ne_hdd;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_ne_hdd;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_ne_hdd
            (
                hddkey character varying(255) NOT NULL,
                update_time timestamp(6) without time zone NOT NULL,
                diskutil character varying(255),
                filesysname character varying(255),
                hddno integer NOT NULL,
                mounton character varying(255),
                totalsize character varying(255),
                usage_percent character varying(255) NOT NULL,
                nekey character varying(255) NOT NULL,
                node_key integer,
                CONSTRAINT nms_ne_hdd_pkey PRIMARY KEY (hddkey, update_time),
                CONSTRAINT fk50wlo52iwkd8yc7w0pyi6pir9 FOREIGN KEY (node_key)
                    REFERENCES public.node_definition (node_key) MATCH SIMPLE
                    ON UPDATE NO ACTION
                    ON DELETE NO ACTION,
                CONSTRAINT fkf4c5606onvnj9g2pvxgttn7tp FOREIGN KEY (nekey)
                    REFERENCES public.nms_ne_detail (nekey) MATCH SIMPLE
                    ON UPDATE NO ACTION
                    ON DELETE NO ACTION
            ) PARTITION BY HASH (hddkey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_ne_hdd_partition%s PARTITION OF public.nms_ne_hdd FOR VALUES WITH (MODULUS 9, REMAINDER %s);',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_ne_hdd
            SELECT * FROM nms_ne_hdd_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_ne_hdd_temp;

            RAISE NOTICE 'Partitioning applied to nms_ne_hdd successfully.';
        ELSE
            RAISE NOTICE 'Table nms_ne_hdd is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_ne_hdd does not exist.';
    END IF;

    -- Process for nms_ne_ram
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_ne_ram'
    ) THEN
        -- Check if the table is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_ne_ram';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_ne_ram_temp AS
            SELECT * FROM public.nms_ne_ram;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_ne_ram;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_ne_ram
            (
                nekey character varying(255) NOT NULL,
                updatetime timestamp(6) without time zone NOT NULL,
                ram_percentusage numeric(38,2),
                ramusage numeric(38,2),
                node_key integer,
                CONSTRAINT nms_ne_ram_pkey PRIMARY KEY (nekey, updatetime),
                CONSTRAINT fkghr2vu6l46xxvcbtwk40jitrm FOREIGN KEY (node_key)
                    REFERENCES public.node_definition (node_key) MATCH SIMPLE
                    ON UPDATE NO ACTION
                    ON DELETE NO ACTION,
                CONSTRAINT fkj0wfkpv03guj0c46fhx99bwk3 FOREIGN KEY (nekey)
                    REFERENCES public.nms_ne_detail (nekey) MATCH SIMPLE
                    ON UPDATE NO ACTION
                    ON DELETE NO ACTION
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_ne_ram_partition%s PARTITION OF public.nms_ne_ram FOR VALUES WITH (MODULUS 9, REMAINDER %s);',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_ne_ram
            SELECT * FROM nms_ne_ram_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_ne_ram_temp;

            RAISE NOTICE 'Partitioning applied to nms_ne_ram successfully.';
        ELSE
            RAISE NOTICE 'Table nms_ne_ram is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_ne_ram does not exist.';
    END IF;

    -- Process for nms_trap_configuration
    IF EXISTS (
        SELECT 1
        FROM pg_catalog.pg_tables
        WHERE schemaname = 'public' AND tablename = 'nms_trap_configuration'
    ) THEN
        -- Check if the table is already partitioned
        SELECT relispartition
        INTO partition_exists
        FROM pg_catalog.pg_class c
        JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relname = 'nms_trap_configuration';

        IF NOT partition_exists THEN
            -- Step 1: Backup data to a temporary table
            CREATE TEMP TABLE nms_trap_configuration_temp AS
            SELECT * FROM public.nms_trap_configuration;

            -- Step 2: Drop the existing table
            DROP TABLE public.nms_trap_configuration;

            -- Step 3: Create the new partitioned table
            CREATE TABLE public.nms_trap_configuration
            (
                nekey character varying(255) NOT NULL,
                trap_oid character varying(255) NOT NULL,
                addc_nw_id smallint,
                alarm_id smallint NOT NULL,
                description character varying(255),
                log_mesg character varying(255),
                ne_type smallint,
                node_key integer,
                notify smallint,
                nwkey numeric(38,0),
                severity smallint,
                trap_type smallint,
                audio smallint,
                CONSTRAINT nms_trap_configuration_pkey PRIMARY KEY (nekey, trap_oid),
                CONSTRAINT fkjnt8g8i4fgujjtj9xcvnf9h8x FOREIGN KEY (nekey)
                    REFERENCES public.nms_ne_detail (nekey) MATCH SIMPLE
                    ON UPDATE NO ACTION
                    ON DELETE NO ACTION
            ) PARTITION BY HASH (nekey);

            -- Step 4: Create partitions
            FOR i IN 0..8 LOOP
                EXECUTE format(
                    'CREATE TABLE public.nms_trap_configuration_partition%s PARTITION OF public.nms_trap_configuration FOR VALUES WITH (MODULUS 9, REMAINDER %s);',
                    i, i
                );
            END LOOP;

            -- Step 5: Insert data into the new partitioned table
            INSERT INTO public.nms_trap_configuration
            SELECT
            nekey,
            trap_oid,
            addc_nw_id,
            alarm_id,
            description,
            log_mesg,
            ne_type::smallint,
            node_key,
            notify,
            nwkey,
            severity,
            trap_type,
            audio
           FROM nms_trap_configuration_temp;

            -- Step 6: Drop the temporary table
            DROP TABLE nms_trap_configuration_temp;

            RAISE NOTICE 'Partitioning applied to nms_trap_configuration successfully.';
        ELSE
            RAISE NOTICE 'Table nms_trap_configuration is already partitioned.';
        END IF;
    ELSE
        RAISE NOTICE 'Table nms_trap_configuration does not exist.';
    END IF;

    -- Process for nms_ne_device_ping_stats
        IF EXISTS (
            SELECT 1
            FROM pg_catalog.pg_tables
            WHERE schemaname = 'public' AND tablename = 'nms_ne_device_ping_stats'
        ) THEN
            -- Check if the table is already partitioned
            SELECT relispartition
            INTO partition_exists
            FROM pg_catalog.pg_class c
            JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
            WHERE n.nspname = 'public' AND c.relname = 'nms_ne_device_ping_stats';

            IF NOT partition_exists THEN
                -- Step 1: Backup data to a temporary table
                CREATE TEMP TABLE nms_ne_device_ping_stats_temp AS
                SELECT * FROM public.nms_ne_device_ping_stats;

                -- Step 2: Drop the existing table
                DROP TABLE public.nms_ne_device_ping_stats;

                -- Step 3: Create the new partitioned table
                CREATE TABLE public.nms_ne_device_ping_stats
                (
                    nekey character varying(255) NOT NULL,
                    packet_loss_percent numeric(38,2),
                    response_time numeric(38,2),
                    updated_on timestamp(6) without time zone,
                    CONSTRAINT nms_ne_device_ping_stats_pkey PRIMARY KEY (nekey)
                ) PARTITION BY HASH (nekey);

                -- Step 4: Create partitions
                FOR i IN 0..8 LOOP
                    EXECUTE format(
                        'CREATE TABLE public.nms_ne_device_ping_stats_partition%s PARTITION OF public.nms_ne_device_ping_stats FOR VALUES WITH (MODULUS 9, REMAINDER %s);',
                        i, i
                    );
                END LOOP;

                -- Step 5: Insert data into the new partitioned table
                INSERT INTO public.nms_ne_device_ping_stats
                SELECT * FROM nms_ne_device_ping_stats_temp;

                -- Step 6: Drop the temporary table
                DROP TABLE nms_ne_device_ping_stats_temp;

                RAISE NOTICE 'Partitioning applied to nms_ne_device_ping_stats successfully.';
            ELSE
                RAISE NOTICE 'Table nms_ne_device_ping_stats is already partitioned.';
            END IF;
        ELSE
            RAISE NOTICE 'Table nms_ne_device_ping_stats does not exist.';
        END IF;

         -- Process for nms_ne_device_stats
            IF EXISTS (
                SELECT 1
                FROM pg_catalog.pg_tables
                WHERE schemaname = 'public' AND tablename = 'nms_ne_device_stats'
            ) THEN
                -- Check if the table is already partitioned
                SELECT relispartition
                INTO partition_exists
                FROM pg_catalog.pg_class c
                JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
                WHERE n.nspname = 'public' AND c.relname = 'nms_ne_device_stats';

                IF NOT partition_exists THEN
                    -- Step 1: Backup data to a temporary table
                    CREATE TEMP TABLE nms_ne_device_stats_temp AS
                    SELECT * FROM public.nms_ne_device_stats;

                    -- Step 2: Drop the existing table
                    DROP TABLE public.nms_ne_device_stats;

                    -- Step 3: Create the new partitioned table
                    CREATE TABLE public.nms_ne_device_stats
                    (
                        cpu_hw_interrupt character varying(255),
                        cpu_idle character varying(255),
                        cpu_nice character varying(255),
                        cpu_percent_usage numeric(38,2) NOT NULL,
                        cpu_steal character varying(255),
                        cpu_system character varying(255),
                        cpu_trend_count smallint NOT NULL,
                        cpu_userspace character varying(255),
                        cpu_wait character varying(255),
                        hdd_mount_on jsonb,
                        hdd_total_size character varying(255),
                        hdd_usage_percent character varying(255) NOT NULL,
                        ram_percent_usage numeric(38,2),
                        ram_usage numeric(38,2),
                        cpu_sw_interrupt character varying(255),
                        node_key integer NOT NULL,
                        nekey character varying(255) NOT NULL,
                        CONSTRAINT nms_ne_device_stats_pkey PRIMARY KEY (nekey, node_key),
                        CONSTRAINT fk4s7rd5rgq7fghfl9qq5no07l3 FOREIGN KEY (node_key)
                            REFERENCES public.node_definition (node_key) MATCH SIMPLE
                            ON UPDATE NO ACTION
                            ON DELETE NO ACTION,
                        CONSTRAINT fke8oa3kthvc8f8bog1js7wd2av FOREIGN KEY (nekey)
                            REFERENCES public.nms_ne_detail (nekey) MATCH SIMPLE
                            ON UPDATE NO ACTION
                            ON DELETE NO ACTION
                    ) PARTITION BY HASH (nekey);

                    -- Step 4: Create partitions
                    FOR i IN 0..8 LOOP
                        EXECUTE format(
                            'CREATE TABLE public.nms_ne_device_stats_partition%s PARTITION OF public.nms_ne_device_stats FOR VALUES WITH (MODULUS 9, REMAINDER %s);',
                            i, i
                        );
                    END LOOP;

                    -- Step 5: Insert data into the new partitioned table
                    INSERT INTO public.nms_ne_device_stats
                    SELECT * FROM nms_ne_device_stats_temp;

                    -- Step 6: Drop the temporary table
                    DROP TABLE nms_ne_device_stats_temp;

                    RAISE NOTICE 'Partitioning applied to nms_ne_device_stats successfully.';
                ELSE
                    RAISE NOTICE 'Table nms_ne_device_stats is already partitioned.';
                END IF;
            ELSE
                RAISE NOTICE 'Table nms_ne_device_stats does not exist.';
            END IF;
END; $$ LANGUAGE plpgsql;
