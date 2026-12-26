# Parking App

Aplikacion për menaxhimin e parkingut me JavaFX 21, Java 17, Maven dhe MySQL 8.3 (CRUD: regjistrim hyrjeje, llogaritje daljeje/çmimi, fshirje).

## Database
Ekzekuto skriptin `database.sql` në MySQL:

```sql
CREATE DATABASE IF NOT EXISTS parking_db;
USE parking_db;

CREATE TABLE IF NOT EXISTS automjetet (
    id INT AUTO_INCREMENT PRIMARY KEY,
    targa VARCHAR(20) NOT NULL,
    lloji VARCHAR(30) NOT NULL,
    hyrja DATETIME NOT NULL,
    dalja DATETIME NULL,
    cmimi DOUBLE DEFAULT 0.0
);

Kredencialet e mia nuk shfaqen (lexohen nga `DB_URL`, `DB_USER`, `DB_PASS` te `DBConnection.java`).