CREATE TABLE Developer_Record(
developer_id INT AUTO_INCREMENT PRIMARY KEY,
developer_name VARCHAR(32) NOT NULL
);

-- Main User
CREATE TABLE User_Record(
steam_id INT AUTO_INCREMENT PRIMARY KEY,
username VARCHAR(32) NOT NULL
);

CREATE TABLE Game_Record (
-- Main parameters
game_id INT AUTO_INCREMENT PRIMARY KEY,
game_name VARCHAR(255) NOT NULL,
genre VARCHAR(255) NOT NULL,
status ENUM("Available", "Unavailable"),
release_date DATE NOT NULL,
-- FK
developer_id INT NOT NULL,
FOREIGN KEY (developer_id) REFERENCES Developer_Record(developer_id)
);

CREATE TABLE Transaction_Record(
receipt_no INT AUTO_INCREMENT PRIMARY KEY,
purchase_date DATE NOT NULL,
payment_method ENUM("e-wallet", "card"),
game_price DECIMAL(10,2) NOT NULL,
transaction_status ENUM("Completed", "Ongoing", "Cancelled"),
-- FK
steam_id INT NOT NULL,
game_id INT NOT NULL,
FOREIGN KEY(steam_id) REFERENCES User_Record(steam_id),
FOREIGN KEY(game_id) REFERENCES Game_Record(game_id)
);

-- User Support
CREATE TABLE User_Library(
steam_id INT,
game_id INT,
PRIMARY KEY (steam_id, game_id),
FOREIGN KEY (steam_id) REFERENCES User_Record(steam_id),
FOREIGN KEY (game_id) REFERENCES Game_Record(game_id),
lib_status ENUM("Available", "Unavailable"),
date_added DATE NOT NULL
);

CREATE TABLE User_Favorites(
steam_id INT,
game_id INT,
PRIMARY KEY (steam_id, game_id),
FOREIGN KEY (steam_id) REFERENCES User_Record(steam_id),
FOREIGN KEY (game_id) REFERENCES Game_Record(game_id),
date_added DATE NOT NULL
);

CREATE TABLE User_Wishlist(
steam_id INT,
game_id INT,
PRIMARY KEY (steam_id, game_id),
FOREIGN KEY (steam_id) REFERENCES User_Record(steam_id),
FOREIGN KEY (game_id) REFERENCES Game_Record(game_id),
priority INT,
date_added DATE NOT NULL
);
