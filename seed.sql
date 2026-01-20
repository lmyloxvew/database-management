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