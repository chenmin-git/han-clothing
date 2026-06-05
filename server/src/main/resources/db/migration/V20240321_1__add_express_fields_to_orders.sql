ALTER TABLE `order`
ADD COLUMN `express_company` varchar(50) DEFAULT NULL COMMENT '快递公司' AFTER `tracking_number`,
ADD COLUMN `express_no` varchar(50) DEFAULT NULL COMMENT '快递单号' AFTER `express_company`; 