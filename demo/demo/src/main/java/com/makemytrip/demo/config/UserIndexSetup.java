package com.makemytrip.demo.config;

import com.makemytrip.demo.models.Users;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.stereotype.Component;

// Makes the database itself refuse two accounts with the same email.
@Component
@ConditionalOnProperty("app.mongo.create-indexes")
public class UserIndexSetup implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(UserIndexSetup.class);

    private final MongoTemplate mongoTemplate;

    public UserIndexSetup(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            mongoTemplate.indexOps(Users.class)
                    .createIndex(new Index().on("email", Sort.Direction.ASC).unique());
        } catch (DataAccessException ex) {
            log.error("Could not create the unique email index. Check the database connection, "
                    + "and check the Users collection for two accounts with the same email.", ex);
        }
    }
}
