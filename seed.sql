-- 初始化数据
-- 插入分类
INSERT INTO category(name) VALUES ('计算机'), ('文学'), ('历史');

-- 插入用户 (Alice ID通常为2)
INSERT INTO app_user(username, password_hash, is_admin) VALUES
                                                            ('admin', '123', TRUE), ('alice', '123', FALSE), ('bob', '123', FALSE);

-- 插入图书
INSERT INTO book(isbn, title, author, category_id) VALUES
                                                       ('9787111', '深入理解Java虚拟机', '周志明', (SELECT category_id FROM category WHERE name='计算机')),
                                                       ('9787222', '三体', '刘慈欣', (SELECT category_id FROM category WHERE name='文学'));

-- 插入副本 (每本书插2本)
INSERT INTO book_copy(book_id, status) SELECT book_id, 'available' FROM book;
INSERT INTO book_copy(book_id, status) SELECT book_id, 'available' FROM book;

--- 以下为更多数据
-- category表
INSERT INTO category (name) VALUES
                                ('科幻小说'),
                                ('经济管理'),
                                ('心理学'),
                                ('艺术设计'),
                                ('少儿读物'),
                                ('人物传记');
-- book表
-- 1. 计算机类补充
INSERT INTO book (isbn, title, author, publisher, publish_date, category_id) VALUES
                                                                                 ('9787111213826', 'Java编程思想', 'Bruce Eckel', '机械工业出版社', '2007-06-01', (SELECT category_id FROM category WHERE name = '计算机')),
                                                                                 ('9787115546081', '架构整洁之道', 'Robert C. Martin', '人民邮电出版社', '2020-09-01', (SELECT category_id FROM category WHERE name = '计算机'));

-- 2. 科幻类
INSERT INTO book (isbn, title, author, publisher, publish_date, category_id) VALUES
                                                                                 ('9787536692930', '三体II：黑暗森林', '刘慈欣', '重庆出版社', '2008-05-01', (SELECT category_id FROM category WHERE name = '科幻小说')),
                                                                                 ('9787229030933', '银河系漫游指南', '道格拉斯·亚当斯', '重庆出版社', '2011-07-01', (SELECT category_id FROM category WHERE name = '科幻小说')),
                                                                                 ('9787539964553', '沙丘', '弗兰克·赫伯特', '江苏文艺出版社', '2014-02-01', (SELECT category_id FROM category WHERE name = '科幻小说'));

-- 3. 历史类
INSERT INTO book (isbn, title, author, publisher, publish_date, category_id) VALUES
                                                                                 ('9787508647357', '人类简史', '尤瓦尔·赫拉利', '中信出版社', '2014-11-01', (SELECT category_id FROM category WHERE name = '历史')),
                                                                                 ('9787108010362', '万历十五年', '黄仁宇', '三联书店', '1997-05-01', (SELECT category_id FROM category WHERE name = '历史'));

-- 4. 经济管理类
INSERT INTO book (isbn, title, author, publisher, publish_date, category_id) VALUES
                                                                                 ('9787508663814', '穷查理宝典', '彼得·考夫曼', '中信出版社', '2016-08-01', (SELECT category_id FROM category WHERE name = '经济管理')),
                                                                                 ('9787508616339', '原则', '瑞·达利欧', '中信出版社', '2018-01-01', (SELECT category_id FROM category WHERE name = '经济管理'));

-- 5. 心理学与艺术
INSERT INTO book (isbn, title, author, publisher, publish_date, category_id) VALUES
                                                                                 ('9787508696348', '被讨厌的勇气', '岸见一郎', '机械工业出版社', '2019-10-01', (SELECT category_id FROM category WHERE name = '心理学')),
                                                                                 ('9787544270878', '设计心理学', '唐纳德·诺曼', '中信出版社', '2015-05-01', (SELECT category_id FROM category WHERE name = '艺术设计'));
-- book-copy表
INSERT INTO book_copy (book_id, status)
SELECT b.book_id, 'available'
FROM book b
         CROSS JOIN generate_series(1, 5) -- 每本书重复生成 5 次
WHERE NOT EXISTS (SELECT 1 FROM book_copy bc WHERE bc.book_id = b.book_id);