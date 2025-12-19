package org.example;

import java.net.HttpURLConnection;
import java.net.URL;

public class SimpleHttpProducer {

    public static void main(String[] args) throws Exception {

        String brokerUrl = "http://localhost:8080";
        String topic = "test-topic";

        for (int i = 0; i < 5; i++) {
            send(brokerUrl, topic, "key1", "message-" + i);
            System.out.println("Produced: message-" + i);
            Thread.sleep(500);
        }
    }

    private static void send(
            String brokerUrl,
            String topic,
            String key,
            String value
    ) throws Exception {

        URL url = new URL(brokerUrl + "/topics/" + topic + "/produce");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json");

        String body = String.format(
                "{\"key\":\"%s\",\"value\":\"%s\"}",
                key,
                value
        );

        conn.getOutputStream().write(body.getBytes());
        conn.getInputStream().close();
    }
}
