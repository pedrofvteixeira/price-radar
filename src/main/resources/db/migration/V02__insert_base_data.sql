-- ------------------------------------------------------------
-- CATEGORIES
-- ------------------------------------------------------------
insert into categories ("id", "group", "subgroup") values (1, 'Realty', 'Residential');
insert into categories ("id", "group", "subgroup") values (2, 'Realty', 'Commercial');
insert into categories ("id", "group", "subgroup") values (3, 'Realty', 'Industrial');
insert into categories ("id", "group", "subgroup") values (4, 'Electronics', 'Laptops');
insert into categories ("id", "group", "subgroup") values (5, 'Electronics', 'Desktops');
insert into categories ("id", "group", "subgroup") values (6, 'Electronics', 'Smartphones');
insert into categories ("id", "group", "subgroup") values (7, 'Electronics', 'Wearables');
insert into categories ("id", "group", "subgroup") values (8, 'Electronics', 'Tablets');
insert into categories ("id", "group", "subgroup") values (9, 'Electronics', 'Audio-and-TV');
insert into categories ("id", "group", "subgroup") values (10, 'Electronics', 'Consumables');

-- ------------------------------------------------------------
-- DOMAINS
-- ------------------------------------------------------------
-- insert into domains ("id", "price_xpath", "decimals_price_xpath", "decimals_are_separate", "price_group_symbol", "price_decimal_symbol", "name_xpath", "additional_xpaths")
-- values ('bpiexpressoimobiliario.pt', '//section[@class="announce-header"]//div[@class="order-md-last"]//div[@class="announce-price"]/strong', null, false, ' ', '.', '//section[@class="announce-header"]//h1[@class="announce-title"]', '{ "location": "//section[@class=\"announce-header\"]//div[@class=\"announce-location\"]/span" }');

insert into domains ("id", "price_xpath", "decimals_price_xpath", "decimals_are_separate", "price_group_symbol", "price_decimal_symbol", "name_xpath", "thumbnail_xpath", "additional_xpaths")
values ('casa.sapo.pt', '//div[@class="detail-title-price"]//div[@class="detail-title-price-value"]', null, false, '.', ',', '//div[@class="detail-section detail-title"]/h1', null, '{ "location": "//div[@class=\"detail-title-location\"]" }');

insert into domains ("id", "price_xpath", "decimals_price_xpath", "decimals_are_separate", "price_group_symbol", "price_decimal_symbol", "name_xpath", "thumbnail_xpath", "additional_xpaths")
values ('idealista.pt', '//span[@class="info-data-price"]/span', null, false, '.', ',', '//span[@class="main-info__title-main"]', '//div[@class="main-image_first"]//img', '{ "location": "//span[@class=\"main-info__title-minor\"]" }');

insert into domains ("id", "price_xpath", "decimals_price_xpath", "decimals_are_separate", "price_group_symbol", "price_decimal_symbol", "name_xpath", "thumbnail_xpath", "additional_xpaths")
values ('imovirtual.com', '//header[@class="css-sos826 efcnut31"]//strong', null, false, ' ', '.', '//header[@class="css-sos826 efcnut31"]//h1', null, '{ "location": "//div[@class=\"css-z9gx1y e3ustps0\"]" }');

-- insert into domains ("id", "price_xpath", "decimals_price_xpath", "decimals_are_separate", "price_group_symbol", "price_decimal_symbol", "name_xpath", "thumbnail_xpath", "additional_xpaths")
-- values ('mediamarkt.pt', '//span[@class="bigprices active"]/div/div[2]', null, false, '', '.', '//div[@class="main"]/div[@class="title"]', null, '{ "energy-tag": "//div[@class=\"product-energy-tag energy-f\"]//div[@class=\"energy-tag\"]" }');

insert into domains ("id", "price_xpath", "decimals_price_xpath", "decimals_are_separate", "price_group_symbol", "price_decimal_symbol", "name_xpath", "thumbnail_xpath", "additional_xpaths")
values ('olx.pt', '//div[@class="css-e2ir3r"]//h3[@class="css-12vqlj3"]', null, true, '.', ',', '//div[@class="css-6u8zs6"]//div[@class="css-1yzzyg0"]/h4', null, '{ "posted-at": "//span[@class=\"css-fscvqi er34gjf0\"]//span[@class=\"css-19yf5ek\"]", "location": "//p[@class=\"css-b5m1rv er34gjf0\"]" }');

insert into domains ("id", "price_xpath", "decimals_price_xpath", "decimals_are_separate", "price_group_symbol", "price_decimal_symbol", "name_xpath", "thumbnail_xpath")
values ('worten.pt', '//span[@class="price--lg price--mixed price--B price"]//span[@class="value"]/span[@class="integer"]', '//span[@class="price--lg price--mixed price--B price"]//span[@class="value"]/span[@class="decimal"]', true, '', ',', '//div[@class="product-header__title"]/h1[@class="title"]/span', null);
