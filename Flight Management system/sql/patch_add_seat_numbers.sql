USE flightapp;
-- Add seat_numbers column if it doesn't exist
SELECT COUNT(*) INTO @colExists FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='flightapp' AND TABLE_NAME='bookings' AND COLUMN_NAME='seat_numbers';
SET @s = IF(@colExists=0, 'ALTER TABLE bookings ADD COLUMN seat_numbers VARCHAR(255) DEFAULT NULL;', 'SELECT "noop";');
PREPARE stmt FROM @s;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Update sample flight prices to INR values when those flights exist
UPDATE flights SET price = CASE
  WHEN flight_number='FA100' THEN 29999.00
  WHEN flight_number='FB200' THEN 19950.00
  WHEN flight_number='FC300' THEN 4500.00
  WHEN flight_number='FD400' THEN 3200.00
  ELSE price END;

-- Update existing sample bookings with seat numbers where appropriate
UPDATE bookings SET seat_numbers = CASE WHEN id=1 THEN 'A1' WHEN id=2 THEN 'B1,B2' ELSE seat_numbers END;
