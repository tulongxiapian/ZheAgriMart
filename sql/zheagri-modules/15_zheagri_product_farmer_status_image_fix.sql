SET NAMES utf8mb4;

USE zheagri_product;

UPDATE za_product
SET status = '0',
    update_time = NOW()
WHERE is_deleted = 0
  AND audit_status = '0'
  AND status = '1'
  AND remark LIKE '农户发布|%';

UPDATE za_product_sku s
JOIN za_product p ON p.product_id = s.product_id
SET s.image_url = p.main_image,
    s.update_time = NOW()
WHERE p.is_deleted = 0
  AND s.is_deleted = 0
  AND p.main_image <> ''
  AND (s.image_url = '' OR s.image_url <> p.main_image);

INSERT INTO za_product_image (product_id, image_url, image_type, sort, create_time, update_time, is_deleted)
SELECT p.product_id, p.main_image, '0', 1, NOW(), NOW(), 0
FROM za_product p
LEFT JOIN za_product_image pi ON pi.product_id = p.product_id AND pi.is_deleted = 0
WHERE p.is_deleted = 0
  AND p.main_image <> ''
  AND pi.image_id IS NULL;
