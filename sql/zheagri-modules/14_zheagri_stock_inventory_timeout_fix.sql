SET NAMES utf8mb4;

USE zheagri_stock;

SET @idx_exists := (
  SELECT COUNT(1)
  FROM information_schema.statistics
  WHERE table_schema = 'zheagri_stock'
    AND table_name = 'za_inventory'
    AND index_name = 'idx_inventory_deleted_update_id'
);
SET @sql := IF(@idx_exists = 0,
  'ALTER TABLE zheagri_stock.za_inventory ADD INDEX idx_inventory_deleted_update_id (is_deleted, update_time, inventory_id)',
  'SELECT ''idx_inventory_deleted_update_id exists'''
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx_exists := (
  SELECT COUNT(1)
  FROM information_schema.statistics
  WHERE table_schema = 'zheagri_stock'
    AND table_name = 'za_inventory'
    AND index_name = 'idx_inventory_deleted_seller_update'
);
SET @sql := IF(@idx_exists = 0,
  'ALTER TABLE zheagri_stock.za_inventory ADD INDEX idx_inventory_deleted_seller_update (is_deleted, seller_id, update_time, inventory_id)',
  'SELECT ''idx_inventory_deleted_seller_update exists'''
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx_exists := (
  SELECT COUNT(1)
  FROM information_schema.statistics
  WHERE table_schema = 'zheagri_stock'
    AND table_name = 'za_inventory'
    AND index_name = 'idx_inventory_deleted_sku_update'
);
SET @sql := IF(@idx_exists = 0,
  'ALTER TABLE zheagri_stock.za_inventory ADD INDEX idx_inventory_deleted_sku_update (is_deleted, sku_id, update_time, inventory_id)',
  'SELECT ''idx_inventory_deleted_sku_update exists'''
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
