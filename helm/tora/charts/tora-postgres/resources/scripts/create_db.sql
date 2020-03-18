CREATE TABLE IF NOT EXISTS public.comparable_data
(
    uuid VARCHAR(36) NOT NULL,
    xUserId VARCHAR(36) NOT NULL,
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
) PARTITION BY list (psn);

CREATE TABLE IF NOT EXISTS public.letter_indication (
    uuid character varying(36) NOT NULL,
    xUserId VARCHAR(36) NOT NULL,
    psn INT,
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
) PARTITION BY list (psn);

CREATE TABLE IF NOT EXISTS public.neural_network
(
    uuid VARCHAR(36) PRIMARY KEY NOT NULL,
    xUserId VARCHAR(36) NOT NULL,
    nnType VARCHAR(20) NOT NULL,
    nnBytes BYTEA,
    filterLetters VARCHAR(100),
    crossValidationResult double precision,
    nnPart integer
);
CREATE UNIQUE INDEX IF NOT EXISTS neural_network_uuid_index ON public.neural_network (uuid);


CREATE TABLE IF NOT EXISTS public.letter_response (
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

CREATE TABLE IF NOT EXISTS classify_response
(
    xUserId VARCHAR(36),
    psn INT,
    pagePrefix VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS public.action_status
(
    xUserId VARCHAR(36),
    transactionId VARCHAR(36),
    psn INT,
    imageStatusEnum VARCHAR(100),
    updateTime TIMESTAMP
);


CREATE TABLE IF NOT EXISTS public.train_page_status
(
    xUserId VARCHAR(36),
    transactionId VARCHAR(36),
    psn INT,
    pageTrainStatusEnum VARCHAR(100),
    pageTrainStatusEnumParams VARCHAR(1000),
    pageCrossValidationResult DOUBLE PRECISION,
    countLettersMap VARCHAR(300),
    updateTime TIMESTAMP
);

CREATE TABLE IF NOT EXISTS public.train_result
(
    xUserId VARCHAR(36),
    transactionId VARCHAR(36),
    goodPages VARCHAR(1000),
    badPages VARCHAR(1000),
    trainStatusEnum VARCHAR(100),
    trainStatusEnumParams VARCHAR(1000),
    crossValidationResult DOUBLE PRECISION,
    countLettersMap VARCHAR(300),
    updateTime TIMESTAMP,
    hostId VARCHAR(36)
);

CREATE TABLE IF NOT EXISTS public.upload_images
(
    xUserId    VARCHAR(36),
    psn        INT,
    scale      INT,
    imageBytes BYTEA,
    origImageBytes BYTEA
);

CREATE TABLE IF NOT EXISTS public.image_metadata
(
    xUserId VARCHAR(36),
    psn INT,
    nosachType VARCHAR(20),
    avgLetterWidth INT,
    maxLetterHeight INT,
    threshold INT,
    numOfExpectedLetters INT,
    numOfFetchLetters INT,
    humash VARCHAR(20),
    perek VARCHAR(3),
    pasuk VARCHAR(3),
    word INT,
    numOfLines INT,
    firstLineSize INT
);

CREATE TABLE IF NOT EXISTS public.pre_train_matrix
(
    xUserId VARCHAR(36),
    transactionId VARCHAR(36),
    numOfRequests INT,
    psn INT,
    matrix BYTEA
);