-- 交易记录测试数据（假设用户ID=1，账户ID=1-3，分类ID=1-8）

-- 支出记录
INSERT INTO transaction (user_id, type, category_id, account_id, amount, remark, transaction_date, status) VALUES
(1, 'expense', 1, 1, 50.00, '午餐', '2024-01-15', 'active'),
(1, 'expense', 1, 1, 35.50, '早餐', '2024-01-16', 'active'),
(1, 'expense', 2, 1, 200.00, '打车', '2024-01-16', 'active'),
(1, 'expense', 3, 2, 899.00, '买衣服', '2024-01-17', 'active'),
(1, 'expense', 4, 1, 3500.00, '房租', '2024-01-18', 'active'),
(1, 'expense', 5, 1, 299.00, '看电影', '2024-01-19', 'active'),
(1, 'expense', 6, 2, 120.00, '买书', '2024-01-20', 'active'),
(1, 'expense', 1, 1, 68.00, '晚餐', '2024-01-20', 'active'),

-- 收入记录
(1, 'income', 7, 1, 8000.00, '工资', '2024-01-10', 'active'),
(1, 'income', 8, 1, 500.00, '奖金', '2024-01-15', 'active'),
(1, 'income', 8, 2, 200.00, '红包', '2024-01-20', 'active'),

-- 转账记录
(1, 'transfer', NULL, 1, 1000.00, '转到余额宝', '2024-01-12', 'active'),
(1, 'transfer', NULL, 2, 500.00, '转到银行卡', '2024-01-18', 'active');

-- 更新账户余额（示例，实际应该由后端自动计算）
-- 这里假设初始账户余额为0，按交易顺序计算
-- 账户1: +8000(工资) +500(奖金) -50(午餐) -35.5(早餐) -200(打车) -3500(房租) -299(娱乐) -68(晚餐) -1000(转出) = 3347.5
-- 账户2: +1000(转入) -899(购物) -120(学习) +200(红包) -500(转出) = -319
-- 账户3: 0

UPDATE account SET balance = 3347.50 WHERE id = 1;
UPDATE account SET balance = 681.00 WHERE id = 2;
UPDATE account SET balance = 0.00 WHERE id = 3;
