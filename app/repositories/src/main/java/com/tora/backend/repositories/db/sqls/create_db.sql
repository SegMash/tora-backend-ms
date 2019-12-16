CREATE TABLE public.comparable_data
(
    uuid VARCHAR(36) PRIMARY KEY NOT NULL,
    xUserId VARCHAR(36) NOT NULL,
    charType INT,
    xLeft INT,
    yTop INT,
    width INT,
    height INT,
    gridLeft INT,
    gridRight INT,
    gridTop INT,
    gridBottom INT,
    itemIdxInPage INT,
    psn INT,
    lineNum INT,
    letterIndicationsRef VARCHAR(36),
    comparableDataGroupRef VARCHAR(36),
    imageBytes BYTEA
);

CREATE UNIQUE INDEX comparable_data_uuid_index ON public.comparable_data (uuid);

CREATE TABLE public.letter_indication (
    uuid character varying(36) NOT NULL,
    xUserId VARCHAR(36) NOT NULL,
    reasonenum character varying(100),
    letterlist character varying(20),
    startx integer,
    endx integer,
    starty integer,
    endy integer,
    commonpercent double precision,
    mindistanceofletters integer,
    hidebydefault boolean,
    letterindicationgroupref character varying(36),
    comparabledatagroupref character varying(36)
);

CREATE UNIQUE INDEX letter_indication_uuid_index ON public.letter_indication USING btree (uuid);

CREATE TABLE public.neural_network
(
    uuid VARCHAR(36) PRIMARY KEY NOT NULL,
    xUserId VARCHAR(36) NOT NULL,
    nnType VARCHAR(20) NOT NULL,
    nnBytes BYTEA
);
CREATE UNIQUE INDEX neural_network_uuid_index ON public.neural_network (uuid);


CREATE TABLE public.letter_response (
    xUserId VARCHAR(36) NOT NULL,
    psn integer,
    linenum integer,
    imageuuid character varying(36),
    trained integer,
    classified integer,
    correctchance double precision,
    letterimagebytes bytea,
    wordbytes bytea,
    letterindex integer,
    letteridxinpage integer,
    letteridxinpasuk integer,
    letteridxinword integer,
    countletters integer,
    humashtype character varying(10),
    perektype character varying(3),
    pasuktype character varying(3),
    linetext character varying(100),
    responselettertext character varying(100)
);

CREATE UNIQUE INDEX letter_response_imageuuid_index ON public.letter_response USING btree (imageuuid);