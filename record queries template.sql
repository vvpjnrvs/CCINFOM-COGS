/**
DEVELOPER RECORD==================
**/
-- add record
INSERT INTO developer_record (developer_name) VALUES
('IdkTZY');
-- update record
UPDATE developer_record
SET developer_name = 'IdkTZY2'
WHERE developer_id = 29;
-- delete record
DELETE FROM developer_record
WHERE developer_id = 28;
select * from developer_record;
-- view Developer Record management (order by dev id)
SELECT d.developer_id, d.developer_name, gr.game_name, gr.game_id FROM
developer_record d JOIN game_record gr ON
d.developer_id = gr. developer_id
ORDER BY developer_id ASC;
-- view Developer record management (order by most published)
SELECT d.developer_id, COUNT(gr.developer_id) AS published_count FROM 
developer_record d JOIN game_record gr ON
d.developer_id = gr.developer_id
GROUP BY d.developer_id
ORDER BY published_count;

/**
GAME RECORD==================
**/
-- add record
INSERT INTO Game_Record (game_name, genre, status, release_date, developer_id) VALUES
('Growtopia', 'Sandbox', 'Available', '2013-01-09', 29);
-- update record
UPDATE game_record
SET status = 'Unavailable'
WHERE GAME_ID = 31;
-- delete record
DELETE FROM game_record
WHERE game_id = 31
AND status = 'Unavailable';
-- view Game Record Management
SELECT ur.steam_id, ul.game_id, gr.game_name, gr.status, gr.genre
FROM user_record ur JOIN user_library ul ON
ur.steam_id = ul.steam_id
JOIN game_record gr ON
ul.game_id = gr.game_id
ORDER BY release_date ASC;


/**
USER RECORD==================
**/
-- add record
INSERT INTO User_Record (username) VALUES
('Ewan');
-- update record
UPDATE user_record
SET username = 'Divine'
WHERE steam_id = 51;
-- delete record
DELETE FROM user_record
WHERE steam_id = 51;
-- view User Record management
SELECT * FROM user_record
ORDER BY username ASC;

-- LIBRARY
-- add record
INSERT INTO User_Library (steam_id, game_id, lib_status, date_added) VALUES
(51, 31, 'Available', '2026-11-28');
-- update record	
UPDATE user_library
SET lib_status = 'Unavailable'
WHERE steam_id = 51;
-- view User Library management 
SELECT ul.steam_id, ur.username, gr.game_name
FROM user_library ul JOIN user_record ur ON
ul.steam_id = ur.steam_id JOIN
game_record gr ON
ul.game_id = gr.game_id
WHERE gr.release_date BETWEEN '2019-01-01' AND '2026-12-31' -- filter date
ORDER BY game_name ASC;


-- FAVORITES
-- add record
INSERT INTO User_Favorites (steam_id, game_id, date_added) VALUES
(19, 17, curdate());
-- update record
UPDATE user_favorites
SET date_added = curdate()
WHERE steam_id = 19 AND game_id = 17;
-- delete record
DELETE FROM user_favorites
WHERE steam_id = 19 AND game_id = 17;
-- view User Favorites management
SELECT uf.steam_id, ur.username,gr.game_id, gr.game_name, uf.date_added FROM
user_favorites uf JOIN user_record ur ON
uf.steam_id = ur.steam_id JOIN
game_record gr ON
uf.game_id = gr.game_id
ORDER BY game_name ASC;

-- WISHLIST
-- add record
INSERT INTO User_Wishlist (steam_id, game_id, priority, date_added) VALUES
(1, 1, 1, curdate());
-- update record
UPDATE user_wishlist
SET priority = 2
WHERE steam_id = 1 AND game_id = 1;
-- delete record
DELETE FROM user_wishlist
WHERE steam_id = 1 AND game_id = 1;
-- view User Wishlist (priority)
SELECT uw.steam_id, ur.username, gr.game_name, uw.priority FROM
user_wishlist uw JOIN user_record ur ON
uw.steam_id = ur.steam_id JOIN
game_record gr ON 
uw.game_id = gr.game_id
ORDER BY priority ASC;

-- view User Wishlist (game name)
SELECT uw.steam_id, ur.username, gr.game_name, uw.priority FROM
user_wishlist uw JOIN user_record ur ON
uw.steam_id = ur.steam_id JOIN
game_record gr ON 
uw.game_id = gr.game_id
ORDER BY game_name ASC;

/**
TRANSACTION RECORD==================
**/
-- add record
INSERT INTO Transaction_Record (purchase_date, payment_method, game_price, transaction_status, steam_id, game_id) VALUES
('2019-08-01', 'e-wallet', 1273.96, 'Ongoing', 51, 31);
-- update record
UPDATE transaction_record
SET payment_method = 'card', transaction_status = 'Cancelled'
WHERE receipt_no = 1;
-- delete record	
DELETE FROM transaction_record
WHERE receipt_no = 81 AND transaction_status = 'Cancelled';
-- view Transaction Record management (purchase date old to recent)
SELECT tr.*, gr.game_name FROM
transaction_record tr JOIN game_record gr ON
tr.game_id = gr.game_id
ORDER BY purchase_date ASC;

-- view Transaction Record management (lowest to highest game price)
SELECT tr.*, gr.game_name FROM
transaction_record tr JOIN game_record gr ON
tr.game_id = gr.game_id
ORDER BY game_price ASC;

-- view Transaction Record management (filter by status)
SELECT tr.*, gr.game_name FROM
transaction_record tr JOIN game_record gr ON
tr.game_id = gr.game_id
WHERE tr.transaction_status IN ("Completed", "Ongoing"); -- filter status












/**
REPORTS==================
**/
-- Game Library report
SELECT gr.game_id, gr.game_name, d.developer_name, gr.genre, gr.status, gr.release_date FROM
game_record gr JOIN developer_record d ON
gr.developer_id = d.developer_id
WHERE gr.release_date BETWEEN '2019-01-01' AND '2026-12-31'
ORDER BY gr.release_date ASC;

-- Customer Game Ownership report
SELECT ur.steam_id, ur.username, ul.lib_status, gr.game_name, tr.purchase_date FROM
user_record ur JOIN user_library ul ON
ur.steam_id = ul.steam_id JOIN
transaction_record tr ON
ur.steam_id = tr.steam_id JOIN
game_record gr ON
tr.game_id = gr.game_id
WHERE tr.purchase_date BETWEEN '2019-01-01' AND '2026-12-31' AND
ur.username = 'SinigangSlayer';

-- Game Developer report
SELECT developer_id, developer_name, game_name, published_count
FROM(
SELECT d.developer_id, d.developer_name, gr.game_name, NULL AS published_count, 0 AS sort_order FROM
developer_record d JOIN game_record gr ON
d.developer_id = gr.developer_id
WHERE d.developer_name = 'Valve'
UNION ALL
SELECT NULL AS developer_id, NULL as developer_name, 'Published Count' AS game_name,
COUNT(*) as published_count, 1 AS sort_order FROM
developer_record d JOIN game_record gr ON
d.developer_id = gr.developer_id
WHERE d.developer_name = 'Valve'
) AS dev_result
ORDER BY sort_order, game_name;	

-- Game Purchase Transaction report
SELECT game_id, developer_id, game_name, genre, total_purchases, total_earnings
FROM(
SELECT gr.game_id, d.developer_id, gr.game_name, gr.genre, COUNT(tr.receipt_no) AS total_purchases,
sum(tr.game_price) AS total_earnings, 0 AS sort_order FROM
transaction_record tr JOIN game_record gr ON
tr.game_id = gr.game_id JOIN
developer_record d ON
gr.developer_id = d.developer_id
WHERE d.developer_name = 'Valve' AND
tr.transaction_status = 'Completed'
GROUP BY gr.game_id, d.developer_id, gr.game_name, gr.genre

UNION ALL

SELECT NULL AS game_id, NULL AS developer_id, NULL AS game_name,
'Totals' AS genre, COUNT(tr.receipt_no) AS total_purchases, SUM(tr.game_price) AS total_earnings, 1 AS sort_order FROM
transaction_record tr JOIN game_record gr ON
tr.game_id = gr.game_id JOIN
developer_record d ON
gr.developer_id = d.developer_id
WHERE d.developer_name = 'Valve' AND
tr.transaction_status = 'Completed'
) AS transactions_result
ORDER BY sort_order, total_purchases