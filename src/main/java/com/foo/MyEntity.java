package com.foo;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.EntityListeners;
import dev.morphia.annotations.Id;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@EntityListeners(MyEntityListener.class)
@Entity
public class MyEntity {
    @Id
    private String name;
    private int value;
    private Float aFloat;
    private LocalDate localDate;
    private LocalDateTime localDateTime;

    public String getName() {
        return name;
    }

    public MyEntity setName(final String name) {
        this.name = name;
        return this;
    }

    public int getValue() {
        return value;
    }

    public MyEntity setValue(final int value) {
        this.value = value;
        return this;
    }

    public float getaFloat() {
        return aFloat;
    }
    public MyEntity setaFloat(final float aFloat) {
        this.aFloat = aFloat;
        return this;
    }

    public LocalDate getLocalDate() {
        return localDate;
    }

    public MyEntity setLocalDate(final LocalDate localDate) {
        this.localDate = localDate;
        return this;
    }

    public LocalDateTime getLocalDateTime() {
        return localDateTime;
    }

    public MyEntity setLocalDateTime(final LocalDateTime localDateTime) {
        this.localDateTime = localDateTime;
        return this;
    }

    @Override
    public boolean equals(final Object o) {
        if (!(o instanceof MyEntity)) return false;
        final MyEntity myEntity = (MyEntity) o;
        return getValue() == myEntity.getValue() && Objects.equals(getName(), myEntity.getName()) && Objects.equals(getaFloat(), myEntity.getaFloat()) && Objects.equals(getLocalDate(), myEntity.getLocalDate()) && Objects.equals(getLocalDateTime(), myEntity.getLocalDateTime());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName(), getValue(), getaFloat(), getLocalDate(), getLocalDateTime());
    }

    @Override
    public String toString() {
        return "MyEntity{" +
                "name='" + name + '\'' +
                ", value=" + value +
                ", aFloat=" + aFloat +
                ", localDate=" + localDate +
                ", localDateTime=" + localDateTime +
                '}';
    }
}
