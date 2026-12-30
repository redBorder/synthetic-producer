package net.redborder.utils.producers;

import com.google.gson.Gson;
import org.apache.curator.RetryPolicy;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.retry.ExponentialBackoffRetry;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class KafkaProducer implements IProducer {
    private static final Logger log = LoggerFactory.getLogger(KafkaProducer.class);

    private String brokersString;
    private String topic;
    private String partitionKey = "";
    private org.apache.kafka.clients.producer.KafkaProducer<String, String> producer;

    // Connects to ZK, reads the broker data there, and builds
    // a string like the following: host1:9092,host2:9092.
    // After that, creates a kafka producer with that data.
    public KafkaProducer(String zkConnect, String topic, String partitionKey) {
        // Set the topic
        this.topic = topic;
        if(partitionKey != null) this.partitionKey = partitionKey;

        // Connect to ZooKeeper
        RetryPolicy retryPolicy = new ExponentialBackoffRetry(1000, 3);
        CuratorFramework client = CuratorFrameworkFactory.newClient(zkConnect, retryPolicy);
        client.start();

        // Get the current kafka brokers and its IDs from ZK
        List<String> ids = Collections.emptyList();
        List<String> hosts = new ArrayList<>();

        try {
            ids = client.getChildren().forPath("/brokers/ids");
        } catch (Exception ex) {
            log.error("Couldn't get brokers ids", ex);
        }

        // Get the host and port from each of the brokers
        for (String id : ids) {
            String jsonString = null;

            try {
                jsonString = new String(client.getData().forPath("/brokers/ids/" + id), java.nio.charset.StandardCharsets.UTF_8);
            } catch (Exception ex) {
                log.error("Couldn't parse brokers data", ex);
            }

            if (jsonString != null) {
                try {
                    Gson gson = new Gson();
                    Map json = gson.fromJson(jsonString, Map.class);
                    Object host = json.get("host");
                    Object port = json.get("port");
                    if (host != null && port instanceof Number && ((Number) port).intValue() > 0) {
                        hosts.add(host + ":" + ((Number) port).intValue());
                    } else if (json.get("endpoints") instanceof List && !((List) json.get("endpoints")).isEmpty()) {
                        // Brokers with listeners only publish their endpoints (PLAINTEXT://host:port)
                        String endpoint = ((List) json.get("endpoints")).get(0).toString();
                        hosts.add(endpoint.substring(endpoint.indexOf("://") + 3));
                    }
                } catch (NullPointerException | ClassCastException e) {
                    log.error("Failed converting a JSON tuple to a Map class", e);
                }
            }
        }

        // Close the zookeeper connection
        client.close();

        // Builds the brokers string
        brokersString = String.join(",", hosts);

        // Set the kafka properties for the producer
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, brokersString);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringSerializer");
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringSerializer");
        props.put(ProducerConfig.ACKS_CONFIG, "1");
        props.put(ProducerConfig.RETRIES_CONFIG, "60");
        props.put(ProducerConfig.RETRY_BACKOFF_MS_CONFIG, "1000");
        props.put(ProducerConfig.BATCH_SIZE_CONFIG, "10000");
        props.put(ProducerConfig.LINGER_MS_CONFIG, "500");
        props.put(ProducerConfig.PARTITIONER_CLASS_CONFIG, "net.redborder.utils.producers.SimplePartitioner");

        // Create the producer
        producer = new org.apache.kafka.clients.producer.KafkaProducer<>(props);
    }

    public String getPartitionKey() {
        return partitionKey;
    }

    @Override
    public void send(String message, String key) {
        ProducerRecord<String, String> record = new ProducerRecord<>(topic, key, message);
        producer.send(record);
    }
}
