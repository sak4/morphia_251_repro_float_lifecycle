package com.foo;

import com.mongodb.ConnectionString;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import dev.morphia.Datastore;
import dev.morphia.Morphia;
import dev.morphia.query.filters.Filters;
import org.bson.UuidRepresentation;
import org.jetbrains.annotations.NotNull;
import org.junit.Assert;
import org.testcontainers.containers.MongoDBContainer;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static com.mongodb.MongoClientSettings.builder;

public class ReproducerTest {

    private MongoDBContainer mongoDBContainer;
    private String connectionString;

    private Datastore datastore;

    @Test
    public void reproduce() {
        final MyEntity myEntity = new MyEntity();
        myEntity.setName("test");
        myEntity.setValue(434);
        myEntity.setaFloat(0.1419299999F);
        myEntity.setLocalDate(java.time.LocalDate.of(2024, 6, 12));
        myEntity.setLocalDateTime(java.time.LocalDateTime.now());
        datastore.save(myEntity);
        final MyEntity retrieved = datastore.find(MyEntity.class)
                .filter(Filters
                        .eq("name", "test"))
                .first();
        Assert.assertEquals(434, retrieved.getValue());
        Assert.assertEquals(myEntity, retrieved);
        Assert.assertEquals(myEntity.getName(), retrieved.getName());
        Assert.assertEquals(0, myEntity.getaFloat() - retrieved.getaFloat(), 0.00001);
        Assert.assertEquals(myEntity.getLocalDate(), retrieved.getLocalDate());
        Assert.assertEquals(myEntity.getLocalDateTime(), retrieved.getLocalDateTime());
    }

    @NotNull
    public String databaseName() {
        return "morphia_repro_lifecycle";
    }

    @NotNull
    public String dockerImageName() {
        return "mongo:7";
    }

    @BeforeClass
    private void setup() {
        mongoDBContainer = new MongoDBContainer(dockerImageName());
        mongoDBContainer.start();
        connectionString = mongoDBContainer.getReplicaSetUrl(databaseName());

        MongoClient mongoClient = MongoClients.create(builder()
                .uuidRepresentation(UuidRepresentation.STANDARD)
                .applyConnectionString(new ConnectionString(connectionString))
                .build());

        datastore = Morphia.createDatastore(mongoClient, databaseName());
    }
}
