package net.redborder.utils.scheduler;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;
import net.redborder.utils.producers.IProducer;
import org.junit.Before;
import org.junit.Test;

// Based on the test of pull request #27 (nested partition keys)
public class StandardSchedulerTest {
    private Map<String, Object> message;
    private IProducer producer;
    private StandardScheduler scheduler;

    @Before
    public void before() {
        Map<String, Object> nested = new HashMap<>();
        nested.put("id", "345");
        message = new HashMap<>();
        message.put("id", "123");
        message.put("nested", nested);
        message.put("text", "abc");
        message.put("b", "parent-b");
        message.put("dotted.name", "exact");

        producer = mock(IProducer.class);
        scheduler = new StandardScheduler(null, producer, 1D, 1);
    }

    private String key(String partitionKey) {
        when(producer.getPartitionKey()).thenReturn(partitionKey);
        return scheduler.extractPartitionKey(message);
    }

    @Test
    public void topLevelField() {
        assertEquals("123", key("id"));
    }

    @Test
    public void nestedField() {
        assertEquals("345", key("nested.id"));
    }

    @Test
    public void exactNameWinsOverPath() {
        assertEquals("exact", key("dotted.name"));
    }

    @Test
    public void noPartitionKeyIsNull() {
        // KafkaProducer gives "" when the config has no partitionKey
        assertNull(key(""));
        assertNull(key(null));
    }

    @Test
    public void missingFieldIsNull() {
        assertNull(key("missing"));
        assertNull(key("nested.missing"));
        assertNull(key("missing.id"));
    }

    @Test
    public void pathThroughNonMapIsNull() {
        // "text" is a string: "b" must not be read from the parent message
        assertNull(key("text.b"));
    }
}
