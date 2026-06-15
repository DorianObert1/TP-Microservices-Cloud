package com.utopios.booking.repository;

import com.utopios.booking.model.Booking;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class BookingRepository {

    private final DynamoDbClient dynamoDb;
    private final String tableName;

    public BookingRepository(DynamoDbClient dynamoDb, @Value("${aws.dynamodb.table-name}") String tableName) {
        this.dynamoDb = dynamoDb;
        this.tableName = tableName;
    }

    public Booking save(Booking booking) {
        dynamoDb.putItem(PutItemRequest.builder()
                .tableName(tableName)
                .item(toMap(booking))
                .build());
        return booking;
    }

    public Optional<Booking> findById(String id) {
        GetItemResponse response = dynamoDb.getItem(GetItemRequest.builder()
                .tableName(tableName)
                .key(Map.of("id", AttributeValue.fromS(id)))
                .build());
        if (!response.hasItem() || response.item().isEmpty()) return Optional.empty();
        return Optional.of(fromMap(response.item()));
    }

    public List<Booking> findAll() {
        return dynamoDb.scan(ScanRequest.builder().tableName(tableName).build())
                .items().stream().map(this::fromMap).toList();
    }

    public List<Booking> findByCustomerId(String customerId) {
        QueryResponse response = dynamoDb.query(QueryRequest.builder()
                .tableName(tableName)
                .indexName("customer-index")
                .keyConditionExpression("customerId = :cid")
                .expressionAttributeValues(Map.of(":cid", AttributeValue.fromS(customerId)))
                .build());
        return response.items().stream().map(this::fromMap).toList();
    }

    public void deleteById(String id) {
        dynamoDb.deleteItem(DeleteItemRequest.builder()
                .tableName(tableName)
                .key(Map.of("id", AttributeValue.fromS(id)))
                .build());
    }

    private Map<String, AttributeValue> toMap(Booking b) {
        Map<String, AttributeValue> map = new HashMap<>();
        map.put("id", AttributeValue.fromS(b.getId()));
        map.put("customerId", AttributeValue.fromS(b.getCustomerId()));
        map.put("customerName", AttributeValue.fromS(b.getCustomerName()));
        map.put("eventId", AttributeValue.fromS(b.getEventId()));
        map.put("eventName", AttributeValue.fromS(b.getEventName()));
        map.put("location", AttributeValue.fromS(b.getLocation()));
        map.put("date", AttributeValue.fromS(b.getDate()));
        map.put("quantity", AttributeValue.fromN(String.valueOf(b.getQuantity())));
        map.put("amount", AttributeValue.fromN(String.valueOf(b.getAmount())));
        map.put("ticketKey", AttributeValue.fromS(b.getTicketKey()));
        map.put("ticketUrl", AttributeValue.fromS(b.getTicketUrl()));
        map.put("status", AttributeValue.fromS(b.getStatus()));
        map.put("createdAt", AttributeValue.fromS(b.getCreatedAt()));
        return map;
    }

    private Booking fromMap(Map<String, AttributeValue> m) {
        return Booking.builder()
                .id(m.get("id").s())
                .customerId(m.get("customerId").s())
                .customerName(m.get("customerName").s())
                .eventId(m.get("eventId").s())
                .eventName(m.get("eventName").s())
                .location(m.get("location").s())
                .date(m.get("date").s())
                .quantity(Integer.parseInt(m.get("quantity").n()))
                .amount(Double.parseDouble(m.get("amount").n()))
                .ticketKey(m.get("ticketKey").s())
                .ticketUrl(m.get("ticketUrl").s())
                .status(m.get("status").s())
                .createdAt(m.get("createdAt").s())
                .build();
    }
}
