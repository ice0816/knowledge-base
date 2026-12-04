-- ============================================================
-- 知识库协作平台 数据库初始化脚本
-- 数据库：MySQL 8.0+
-- 使用方式：mysql -u root -p < database/schema.sql
-- 说明：应用层使用 MyBatis-Plus，表结构由本脚本手动创建
-- ============================================================

CREATE DATABASE IF NOT EXISTS knowledge_base
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE knowledge_base;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    username   VARCHAR(50)  NOT NULL COMMENT '用户名（唯一）',
    password   VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密后的密码',
    email      VARCHAR(100) NULL COMMENT '邮箱',
    created_at DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';

-- 分类表
CREATE TABLE IF NOT EXISTS categories (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    name       VARCHAR(50) NOT NULL COMMENT '分类名称（唯一）',
    created_by BIGINT      NULL COMMENT '创建者用户ID',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_categories_name (name),
    KEY idx_categories_created_by (created_by),
    CONSTRAINT fk_categories_creator FOREIGN KEY (created_by) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='分类表';

-- 文章表（含软删除字段）
CREATE TABLE IF NOT EXISTS articles (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    title         VARCHAR(200) NOT NULL COMMENT '标题',
    content       TEXT         NOT NULL COMMENT '正文',
    cover_url     VARCHAR(500) NULL COMMENT '封面图URL',
    author_id     BIGINT       NOT NULL COMMENT '作者用户ID',
    category_id   BIGINT       NULL COMMENT '分类ID',
    comment_count INT          NOT NULL DEFAULT 0 COMMENT '评论数（冗余）',
    is_deleted    TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '软删除标记',
    created_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    KEY idx_articles_author (author_id),
    KEY idx_articles_category (category_id),
    KEY idx_articles_created (created_at),
    CONSTRAINT fk_articles_author FOREIGN KEY (author_id) REFERENCES users (id),
    CONSTRAINT fk_articles_category FOREIGN KEY (category_id) REFERENCES categories (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='文章表';

-- 标签表
CREATE TABLE IF NOT EXISTS tags (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    name       VARCHAR(50) NOT NULL COMMENT '标签名称（唯一）',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_tags_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='标签表';

-- 文章-标签关联表（多对多）
CREATE TABLE IF NOT EXISTS article_tags (
    article_id BIGINT NOT NULL,
    tag_id     BIGINT NOT NULL,
    PRIMARY KEY (article_id, tag_id),
    KEY idx_article_tags_tag (tag_id),
    CONSTRAINT fk_article_tags_article FOREIGN KEY (article_id) REFERENCES articles (id) ON DELETE CASCADE,
    CONSTRAINT fk_article_tags_tag FOREIGN KEY (tag_id) REFERENCES tags (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='文章-标签关联表';

-- 评论表
CREATE TABLE IF NOT EXISTS comments (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    content    TEXT        NOT NULL COMMENT '评论内容',
    article_id BIGINT      NOT NULL COMMENT '文章ID',
    user_id    BIGINT      NOT NULL COMMENT '评论用户ID',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    KEY idx_comments_article (article_id),
    KEY idx_comments_user (user_id),
    CONSTRAINT fk_comments_article FOREIGN KEY (article_id) REFERENCES articles (id) ON DELETE CASCADE,
    CONSTRAINT fk_comments_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='评论表';
