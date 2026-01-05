-- 账户测试数据
USE account_app;

-- 清空账户表
DELETE FROM `account`;

-- 为测试用户（user_id=1）插入初始账户数据
INSERT INTO `account` (`user_id`, `name`, `type`, `balance`, `is_default`, `create_time`, `update_time`, `deleted`) VALUES
(1, '现金钱包', 'cash', 1000.00, 1, NOW(), NOW(), 0),
(1, '工商银行', 'bank', 5000.00, 0, NOW(), NOW(), 0),
(1, '支付宝', 'alipay', 2000.00, 0, NOW(), NOW(), 0),
(1, '微信支付', 'wechat', 1500.00, 0, NOW(), NOW(), 0);

-- 查询验证
SELECT * FROM `account` WHERE `user_id` = 1 ORDER BY `is_default` DESC, `create_time` DESC;
