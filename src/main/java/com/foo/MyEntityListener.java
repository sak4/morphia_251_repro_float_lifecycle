package com.foo;

import dev.morphia.annotations.PostPersist;
import dev.morphia.annotations.PreLoad;
import org.bson.Document;

import java.util.Base64;

public class MyEntityListener {

    @PostPersist
    public void postPersist(Object entity, Document document) {
        if (entity instanceof MyEntity) {
            // Custom logic after persisting MyEntity
            final MyEntity myEntity = (MyEntity) entity;
            document.put("name", Base64.getEncoder().encodeToString(myEntity.getName().getBytes()));
            document.put("value", Base64.getEncoder().encodeToString(Integer.toString(myEntity.getValue()).getBytes()));
            document.put("aFloat", Base64.getEncoder().encodeToString(Float.toString(myEntity.getaFloat()).getBytes()));
            document.put("localDate",
                    Base64.getEncoder().encodeToString(myEntity.getLocalDate().toString().getBytes()));
            document.put("localDateTime",
                    Base64.getEncoder().encodeToString(
                            myEntity.getLocalDateTime().truncatedTo(java.time.temporal.ChronoUnit.MILLIS).toString()
                                    .getBytes()));
            // Truncate the entity's LocalDateTime to milliseconds to match Date precision
            myEntity.setLocalDateTime(myEntity.getLocalDateTime().truncatedTo(java.time.temporal.ChronoUnit.MILLIS));
        }
    }

    @PreLoad
    public void preLoad(Object entity, Document document) {
        if (entity instanceof MyEntity) {
            // Custom logic before loading MyEntity
            String decodedName = new String(Base64.getDecoder().decode((String) document.get("name")));
            int decodedValue = Integer.parseInt(new String(Base64.getDecoder().decode((String) document.get("value"))));
            document.put("name", decodedName);
            document.put("value", decodedValue);

            // Fails with :
            // java.lang.IllegalArgumentException: Can not set java.lang.Float field com.foo.MyEntity.aFloat to org.bson
            // .BsonUndefined
            float decodedFloat = Float.parseFloat(new String(Base64.getDecoder().decode((String) document.get("aFloat"))));

            // This workaround works - using Double instead of Float:
            //double decodedFloat = Double.parseDouble(new String(Base64.getDecoder().decode((String) document.get("aFloat"))));

            document.put("aFloat", decodedFloat);

            // java.time needs to be converted to java.util.Date for Morphia to map it correctly
            String decodedLocalDate = new String(Base64.getDecoder().decode((String) document.get("localDate")));
            java.time.LocalDate localDate = java.time.LocalDate.parse(decodedLocalDate);
            java.util.Date date = java.util.Date
                    .from(localDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant());
            document.put("localDate", date);
            String decodedLocalDateTime = new String(
                    Base64.getDecoder().decode((String) document.get("localDateTime")));
            java.time.LocalDateTime localDateTime = java.time.LocalDateTime.parse(decodedLocalDateTime);
            java.util.Date dateTime = java.util.Date.from(localDateTime.atZone(java.time.ZoneId.of("UTC")).toInstant());
            document.put("localDateTime", dateTime);
        }
    }
}
