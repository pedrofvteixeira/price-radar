-- ------------------------------------------------------------
-- CATEGORIES
-- ------------------------------------------------------------
CREATE TABLE categories
(
    "id"               INTEGER          NOT NULL,
    "group"            VARCHAR(100)     NOT NULL,
    "subgroup"         VARCHAR(100),

    PRIMARY KEY ("id"),
    CONSTRAINT unique_group_subgroup UNIQUE ("group", "subgroup")
);

comment on column categories."id" is 'Id of the category.';
comment on column categories."group" is 'Category group. Examples: realty, automotive, electronics, ...';
comment on column categories."subgroup" is 'Category subgroup. Examples: residential, bikes, laptops, ...';

CREATE INDEX index_categories_group ON categories ("group");
CREATE INDEX index_categories_group_subgroup ON categories ("group", "subgroup");


-- ------------------------------------------------------------
-- DOMAINS
-- ------------------------------------------------------------
CREATE TABLE domains
(
    "id"                            VARCHAR(100)         NOT NULL,
    "price_xpath"                   VARCHAR(500)         NOT NULL,
    "decimals_price_xpath"          VARCHAR(500),
    "decimals_are_separate"         BOOLEAN              NOT NULL DEFAULT FALSE,
    "price_group_symbol"            VARCHAR(1)           NOT NULL DEFAULT '',
    "price_decimal_symbol"          VARCHAR(1)           NOT NULL DEFAULT '.',
    "name_xpath"                    VARCHAR(500),
    "additional_xpaths"             JSON                 NOT NULL DEFAULT '{}',

    PRIMARY KEY ("id")
);

COMMENT ON COLUMN  domains."id" IS 'Domain Id. Examples: idealista.pt, auto.sapo.pt, mediamarkt.pt, ...';
COMMENT ON COLUMN  domains."price_xpath" IS 'Xpath to fetch the price value from the domain.';
COMMENT ON COLUMN  domains."decimals_price_xpath" IS 'Xpath to fetch the decimal side of the price value from the domain.';
COMMENT ON COLUMN  domains."decimals_are_separate" IS 'Some domains have the price split across elements, one having the integer and another one having the decimals part.';
COMMENT ON COLUMN  domains."price_group_symbol" IS 'Symbol used for number grouping. Example: 10000 might be grouped as 10.000 in the domain.';
COMMENT ON COLUMN  domains."price_decimal_symbol" IS 'Symbol used for decimal separation. Example: 9.99 might be used in the domain.';
COMMENT ON COLUMN  domains."name_xpath" IS 'Xpath to fetch the name value from the domain.';
COMMENT ON COLUMN  domains."additional_xpaths" IS 'Other xpaths also deemed relevant to fetch values from the domain.';


-- ------------------------------------------------------------
-- ITEMS
-- ------------------------------------------------------------
CREATE TABLE items
(
    "id"                     UUID                                 NOT NULL,
    "name"                   VARCHAR(500)                         NOT NULL           DEFAULT '',
    "category_id"            INTEGER                              NOT NULL,
    "metadata"               JSON                                 NOT NULL           DEFAULT '{}',
    "created_at"             TIMESTAMP WITH TIME ZONE             NOT NULL           DEFAULT NOW(),
    "last_updated_at"        TIMESTAMP WITH TIME ZONE             NOT NULL           DEFAULT NOW(),
    "active"                 BOOLEAN                              NOT NULL           DEFAULT TRUE,

    PRIMARY KEY ("id")
);

COMMENT ON COLUMN items."id" IS 'Id of the item';
COMMENT ON COLUMN items."category_id" IS 'Id of the category of the item';
COMMENT ON COLUMN items."metadata" IS 'Other attributes also deemed relevant for this item';
COMMENT ON COLUMN items."created_at" IS 'Date the item was created';
COMMENT ON COLUMN items."last_updated_at" IS 'Date when the item was last updated';
COMMENT ON COLUMN items."active" IS 'if the active is active (useful for soft-deletes)';

ALTER TABLE items ADD CONSTRAINT fk_categories FOREIGN KEY ("category_id") REFERENCES categories ("id");


-- ------------------------------------------------------------
-- ITEM PRICES
-- ------------------------------------------------------------
CREATE TABLE item_prices
(
    "item_id"          UUID                                                         NOT NULL,
    "created_at"       TIMESTAMP WITH TIME ZONE                                     NOT NULL           DEFAULT NOW(),
    "price_in_eur"     DECIMAL                      CHECK (price_in_eur >= 0)       NOT NULL,
    "metadata"         JSON                                                         NOT NULL           DEFAULT '{}',

    PRIMARY KEY ("item_id", "created_at")
);

COMMENT ON COLUMN item_prices."item_id" IS 'id of the item';
COMMENT ON COLUMN item_prices."created_at" IS 'Date of the price';
COMMENT ON COLUMN item_prices."price_in_eur" IS 'Price value in EUR';
COMMENT ON COLUMN item_prices."metadata" IS 'Other attributes also deemed relevant for this price';

CREATE INDEX index_item_prices_created_at ON item_prices ("created_at");

ALTER TABLE item_prices ADD CONSTRAINT fk_item_prices FOREIGN KEY ("item_id") REFERENCES items ("id");


-- ------------------------------------------------------------
-- ITEM DOMAINS
-- ------------------------------------------------------------
CREATE TABLE item_domains
(
    "item_id"          UUID                                                         NOT NULL,
    "domain_id"        VARCHAR(100)                                                 NOT NULL,
    "uri"              VARCHAR(5000)                                                NOT NULL,
    "created_at"       TIMESTAMP WITH TIME ZONE                                     NOT NULL           DEFAULT NOW(),
    "metadata"         JSON                                                         NOT NULL           DEFAULT '{}',

    PRIMARY KEY ("item_id", "domain_id")
);

COMMENT ON COLUMN item_domains."item_id" IS 'item id';
COMMENT ON COLUMN item_domains."domain_id" IS 'domain id';
COMMENT ON COLUMN item_domains."created_at" IS 'Date of the price';
COMMENT ON COLUMN item_domains."metadata" IS 'Other attributes also deemed relevant for this price';

CREATE INDEX index_item_domains_uri ON item_domains ("uri");

ALTER TABLE item_domains ADD CONSTRAINT fk_item_domains_item_id FOREIGN KEY ("item_id") REFERENCES items ("id");
ALTER TABLE item_domains ADD CONSTRAINT fk_item_domains_domain_id FOREIGN KEY ("domain_id") REFERENCES domains ("id");
