-- ------------------------------------------------------------
-- CATEGORIES
-- ------------------------------------------------------------
create TABLE categories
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

create index index_categories_group on categories ("group");
create index index_categories_group_subgroup on categories ("group", "subgroup");


-- ------------------------------------------------------------
-- DOMAINS
-- ------------------------------------------------------------
create TABLE domains
(
    "id"                            VARCHAR(100)         NOT NULL,
    "price_xpath"                   VARCHAR(500)         NOT NULL,
    "decimals_price_xpath"          VARCHAR(500),
    "decimals_are_separate"         BOOLEAN              NOT NULL DEFAULT FALSE,
    "price_group_symbol"            VARCHAR(1)           NOT NULL DEFAULT '',
    "price_decimal_symbol"          VARCHAR(1)           NOT NULL DEFAULT '.',
    "name_xpath"                    VARCHAR(500),
    "thumbnail_xpath"               VARCHAR(5000),
    "additional_xpaths"             JSON                 NOT NULL DEFAULT '{}',

    PRIMARY KEY ("id")
);

comment on column  domains."id" is 'Domain Id. Examples: idealista.pt, auto.sapo.pt, mediamarkt.pt, ...';
comment on column  domains."price_xpath" is 'Xpath to fetch the price value from the domain.';
comment on column  domains."decimals_price_xpath" is 'Xpath to fetch the decimal side of the price value from the domain.';
comment on column  domains."decimals_are_separate" is 'Some domains have the price split across elements, one having the integer and another one having the decimals part.';
comment on column  domains."price_group_symbol" is 'Symbol used for number grouping. Example: 10000 might be grouped as 10.000 in the domain.';
comment on column  domains."price_decimal_symbol" is 'Symbol used for decimal separation. Example: 9.99 might be used in the domain.';
comment on column  domains."name_xpath" is 'Xpath to fetch the name value from the domain.';
comment on column  domains."thumbnail_xpath" is 'Xpath to fetch the thumbnail from the domain.';
comment on column  domains."additional_xpaths" is 'Other xpaths also deemed relevant to fetch values from the domain.';


-- ------------------------------------------------------------
-- ITEMS
-- ------------------------------------------------------------
create TABLE items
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

comment on column items."id" is 'Id of the item';
comment on column items."category_id" is 'Id of the category of the item';
comment on column items."metadata" is 'Other attributes also deemed relevant for this item';
comment on column items."created_at" is 'Date the item was created';
comment on column items."last_updated_at" is 'Date when the item was last updated';
comment on column items."active" is 'if the active is active (useful for soft-deletes)';

alter table items add CONSTRAINT fk_categories FOREIGN KEY ("category_id") REFERENCES categories ("id");


-- ------------------------------------------------------------
-- ITEM PRICES
-- ------------------------------------------------------------
create TABLE item_prices
(
    "item_id"          UUID                                                         NOT NULL,
    "created_at"       TIMESTAMP WITH TIME ZONE                                     NOT NULL           DEFAULT NOW(),
    "price_in_eur"     DECIMAL                      CHECK (price_in_eur >= 0)       NOT NULL,
    "metadata"         JSON                                                         NOT NULL           DEFAULT '{}',

    PRIMARY KEY ("item_id", "created_at")
);

comment on column item_prices."item_id" is 'id of the item';
comment on column item_prices."created_at" is 'Date of the price';
comment on column item_prices."price_in_eur" is 'Price value in EUR';
comment on column item_prices."metadata" is 'Other attributes also deemed relevant for this price';

create index index_item_prices_created_at on item_prices ("created_at");

alter table item_prices add CONSTRAINT fk_item_prices FOREIGN KEY ("item_id") REFERENCES items ("id");


-- ------------------------------------------------------------
-- ITEM DOMAINS
-- ------------------------------------------------------------
create TABLE item_domains
(
    "item_id"          UUID                                                         NOT NULL,
    "domain_id"        VARCHAR(100)                                                 NOT NULL,
    "uri"              VARCHAR(5000)                                                NOT NULL,
    "thumbnail_uri"    VARCHAR(5000),
    "created_at"       TIMESTAMP WITH TIME ZONE                                     NOT NULL           DEFAULT NOW(),
    "metadata"         JSON                                                         NOT NULL           DEFAULT '{}',

    PRIMARY KEY ("item_id", "domain_id")
);

comment on column item_domains."item_id" is 'item id';
comment on column item_domains."domain_id" is 'domain id';
comment on column item_domains."created_at" is 'Date of the price';
comment on column item_domains."metadata" is 'Other attributes also deemed relevant for this price';

create index index_item_domains_uri on item_domains ("uri");

alter table item_domains add CONSTRAINT fk_item_domains_item_id FOREIGN KEY ("item_id") REFERENCES items ("id");
alter table item_domains add CONSTRAINT fk_item_domains_domain_id FOREIGN KEY ("domain_id") REFERENCES domains ("id");

-- ------------------------------------------------------------
-- ITEM IMAGES
-- ------------------------------------------------------------
create TABLE item_images
(
    "item_id"          UUID                                                         NOT NULL,
    "url"              VARCHAR(5000)                                                NOT NULL,

    PRIMARY KEY ("item_id", "url")
);

comment on column item_images."item_id" is 'item id';
comment on column item_images."url" is 'url of the image for the item';
