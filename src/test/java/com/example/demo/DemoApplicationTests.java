package com.example.demo;

import com.github.springtestdbunit.DbUnitTestExecutionListener;
import com.github.springtestdbunit.annotation.DatabaseSetup;
import com.github.springtestdbunit.annotation.ExpectedDatabase;
import com.github.springtestdbunit.assertion.DatabaseAssertionMode;
import com.github.springtestdbunit.bean.DatabaseConfigBean;
import com.github.springtestdbunit.bean.DatabaseDataSourceConnectionFactoryBean;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.sql.DataSource;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@TestExecutionListeners(
        listeners = DbUnitTestExecutionListener.class,
        mergeMode = TestExecutionListeners.MergeMode.MERGE_WITH_DEFAULTS
)

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class DemoApplicationTests {


    @Autowired
    MockMvc mockmvc;

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @TestConfiguration
    static class DbUnitConfig {
        @Bean
        public DatabaseConfigBean dbUnitDatabaseConfig() {
            DatabaseConfigBean config = new DatabaseConfigBean();
            config.setQualifiedTableNames(true);
            return config;
        }

        @Bean(name = "dbUnitDatabaseConnection")
        public DatabaseDataSourceConnectionFactoryBean dbUnitDatabaseConnection(
                DataSource dataSource,
                DatabaseConfigBean dbUnitDatabaseConfig
        ) {
            DatabaseDataSourceConnectionFactoryBean bean = new DatabaseDataSourceConnectionFactoryBean(dataSource);
            bean.setDatabaseConfig(dbUnitDatabaseConfig);
            return bean;
        }
    }

    // Средний случай: получение списка всех пользователей (GET /users), когда в БД есть запись
    @DatabaseSetup("/datasets/users-setup.xml")
    @Test
    void findAllUsers_WhenUserExists_ReturnsUser() throws Exception{
        this.mockmvc.perform(get("/users"))
                .andExpectAll(
                        status().isOk(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON),
                        content().json("""
                            [
                              {
                                "city": "Moscow",
                                "date": "2026-12-03T10:00:00Z",
                                "name": "Ilya"
                              }
                            ]
                            """)
                );
    }


    // Средний случай: получение конкретного пользователя по его ID (GET /users/100)
    @DatabaseSetup("/datasets/users-setup.xml")
    @Test
    void findUsersById_WhenUserExists_ReturnsUser() throws Exception{
        this.mockmvc.perform(get("/users/100"))
                .andExpectAll(
                        status().isOk(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON),
                        content().json("""
                              {
                                "city": "Moscow",
                                "date": "2026-12-03T10:00:00Z",
                                "name": "Ilya"
                              }
                            """)
                );
    }

    // Средний случай: создание нового пользователя (POST /users) и проверка, что в БД теперь 2 записи
    @DatabaseSetup("/datasets/users-setup.xml")
    @ExpectedDatabase(value = "/datasets/users-after-create.xml", assertionMode = DatabaseAssertionMode.NON_STRICT_UNORDERED)
    @Test
    void createUser_ReturnsCreatedUser() throws Exception{
        this.mockmvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "city": "Saint Petersburg",
                          "date": "2026-12-03T12:00:00Z",
                          "name": "Vladimir"
                        }
                        """))
                .andExpectAll(
                        status().isOk(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON),
                        content().json("""
                                {
                                  "city": "Saint Petersburg",
                                  "date": "2026-12-03T12:00:00Z",
                                  "name": "Vladimir"
                                }
                                """)
                );
    }


    // Средний случай: полное обновление всех полей существующего пользователя (PATCH /users/100)
    @DatabaseSetup("/datasets/users-setup.xml")
    @ExpectedDatabase(value = "/datasets/users-after-update.xml", assertionMode = DatabaseAssertionMode.NON_STRICT_UNORDERED)
    @Test
    void updateUser_ReturnsUpdatedUser() throws Exception{
        this.mockmvc.perform(patch("/users/100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "city": "Kaliningrad",
                          "date": "2026-12-03T10:00:00Z",
                          "name": "Georgiy"
                        }
                        """))
                .andExpectAll(
                        status().isOk(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON),
                        content().json("""
                                {
                                  "city": "Kaliningrad",
                                  "date": "2026-12-03T10:00:00Z",
                                  "name": "Georgiy"
                                }
                                """)
                );
    }


    // Средний случай: удаление пользователя по ID (DELETE /users/100) и проверка, что таблица стала пустой
    @DatabaseSetup("/datasets/users-setup.xml")
    @ExpectedDatabase(value = "/datasets/empty-users.xml", assertionMode = DatabaseAssertionMode.NON_STRICT_UNORDERED)
    @Test
    void deleteUser_DeletesUserFromDb() throws Exception{
        this.mockmvc.perform(delete("/users/100"))
                .andExpect(status().isOk());
    }

    // Краевой случай: запрос списка всех пользователей (GET /users), когда база данных пуста
    @DatabaseSetup("/datasets/empty-users.xml")
    @Test
    void findAllUsers_ReturnsUsersList() throws Exception{
        this.mockmvc.perform(get("/users"))
                .andExpectAll(
                        status().isOk(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON),
                        content().json("[]")
                );
    }


    // Краевой случай: создание пользователя с граничными значениями (1 символ, кириллица, старт эпохи Unix)
    @DatabaseSetup("/datasets/empty-users.xml")
    @ExpectedDatabase(value = "/datasets/users-after-edge-create.xml", assertionMode = DatabaseAssertionMode.NON_STRICT_UNORDERED)
    @Test
    void createUser_WithBoundaryValues_ReturnsCreatedUser() throws Exception{
        this.mockmvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "city": "А",
                          "date": "1970-01-01T00:00:00Z",
                          "name": "Я"
                        }
                        """))
                .andExpectAll(
                        status().isOk(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON),
                        content().json("""
                                {
                                  "city": "А",
                                  "date": "1970-01-01T00:00:00Z",
                                  "name": "Я"
                                }
                                """)
                );
    }


    // Краевой случай: частичное обновление (передан только city, старые name и date не должны затереться)
    @DatabaseSetup("/datasets/users-setup.xml")
    @ExpectedDatabase(value = "/datasets/users-after-partial-update.xml", assertionMode = DatabaseAssertionMode.NON_STRICT_UNORDERED)
    @Test
    void updateUser_WhenOnlyCityProvided_ReturnsUpdatedUser() throws Exception{
        this.mockmvc.perform(patch("/users/100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "city": "Kaliningrad"
                        }
                        """))
                .andExpectAll(
                        status().isOk(),
                        content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON),
                        content().json("""
                                {
                                  "city": "Kaliningrad",
                                  "date": "2026-12-03T10:00:00Z",
                                  "name": "Ilya"
                                }
                                """)
                );
    }


    // Краевой случай: удаление одного пользователя при наличии нескольких (соседний пользователь должен остаться в БД)
    @DatabaseSetup("/datasets/two-users-setup.xml")
    @ExpectedDatabase(value = "/datasets/users-after-partial-delete.xml", assertionMode = DatabaseAssertionMode.NON_STRICT_UNORDERED)
    @Test
    void deleteUser_WhenMultipleUsersExist_DeletesOnlyTargetUser() throws Exception{
        this.mockmvc.perform(delete("/users/100"))
                .andExpect(status().isOk());
    }

}
