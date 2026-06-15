package com.utopios.event.repository;

import com.utopios.event.model.Event;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class EventRepository {

    private final DynamoDbClient dynamoDb;
    private final String tableName;

    public EventRepository(DynamoDbClient dynamoDb, @Value("${aws.dynamodb.table-name}") String tableName) {
        this.dynamoDb = dynamoDb;
        this.tableName = tableName;
    }

    public Event save(Event event) {
        dynamoDb.putItem(PutItemRequest.builder()
                .tableName(tableName)
                .item(toMap(event))
                .build());
        return event;
    }

    public Optional<Event> findById(String id) {
        GetItemResponse response = dynamoDb.getItem(GetItemRequest.builder()
                .tableName(tableName)
                .key(Map.of("id", AttributeValue.fromS(id)))
                .build());
        if (!response.hasItem() || response.item().isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(fromMap(response.item()));
    }

    public List<Event> findAll() {
        ScanResponse response = dynamoDb.scan(ScanRequest.builder()
                .tableName(tableName)
                .build());
        return response.items().stream().map(this::fromMap).toList();
    }

    public void deleteById(String id) {
        dynamoDb.deleteItem(DeleteItemRequest.builder()
                .tableName(tableName)
                .key(Map.of("id", AttributeValue.fromS(id)))
                .build());
    }

    // Atomic decrement with condition — throws ConditionalCheckFailedException if not enough seats
    public Event reserveSeats(String id, int quantity) {
        UpdateItemResponse response = dynamoDb.updateItem(UpdateItemRequest.builder()
                .tableName(tableName)
                .key(Map.of("id", AttributeValue.fromS(id)))
                .updateExpression("SET availableSeats = availableSeats - :qty")
                .conditionExpression("availableSeats >= :qty AND attribute_exists(id)")
                .expressionAttributeValues(Map.of(
                        ":qty", AttributeValue.fromN(String.valueOf(quantity))
                ))
                .returnValues(ReturnValue.ALL_NEW)
                .build());
        return fromMap(response.attributes());
    }

    private Map<String, AttributeValue> toMap(Event e) {
        return Map.of(
                "id", AttributeValue.fromS(e.getId()),
                "name", AttributeValue.fromS(e.getName()),
                "location", AttributeValue.fromS(e.getLocation()),
                "date", AttributeValue.fromS(e.getDate()),
                "capacity", AttributeValue.fromN(String.valueOf(e.getCapacity())),
                "availableSeats", AttributeValue.fromN(String.valueOf(e.getAvailableSeats())),
                "price", AttributeValue.fromN(String.valueOf(e.getPrice()))
        );
    }

    private Event fromMap(Map<String, AttributeValue> m) {
        return Event.builder()
                .id(m.get("id").s())
                .name(m.get("name").s())
                .location(m.get("location").s())
                .date(m.get("date").s())
                .capacity(Integer.parseInt(m.get("capacity").n()))
                .availableSeats(Integer.parseInt(m.get("availableSeats").n()))
                .price(Double.parseDouble(m.get("price").n()))
                .build();
    }
}
