ALTER TABLE users
    ADD COLUMN wechat_openid VARCHAR(64) UNIQUE;

CREATE INDEX idx_users_wechat_openid ON users (wechat_openid);

COMMENT ON COLUMN users.wechat_openid IS 'WeChat OpenID for OAuth login';
