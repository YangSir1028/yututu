package com.yupi.yupicturebackend;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;

import java.sql.Connection;

public class MysqlConnectionTest {

    @Test
    public void testMysqlConnection() throws Exception {

        System.out.println("========== 开始测试 MySQL ==========");

        HikariConfig config = new HikariConfig();

        config.setDriverClassName("com.mysql.cj.jdbc.Driver");

        config.setJdbcUrl(
                "jdbc:mysql://localhost:3306/yu_picture" +
                        "?serverTimezone=UTC" +
                        "&useSSL=false" +
                        "&allowPublicKeyRetrieval=true" +
                        "&useUnicode=true" +
                        "&characterEncoding=UTF-8"
        );
        config.setUsername("root");
        config.setPassword("123456");

        HikariDataSource dataSource = new HikariDataSource(config);

        try (Connection connection = dataSource.getConnection()) {

            System.out.println("========== MySQL 连接成功 ==========");
            System.out.println("URL：" + connection.getMetaData().getURL());
            System.out.println("数据库：" + connection.getMetaData().getDatabaseProductName());
            System.out.println("版本：" + connection.getMetaData().getDatabaseProductVersion());
        }

        dataSource.close();
    }
}