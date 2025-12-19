package org.example;
import java.net.HttpURLConnection;
import java.net.URL;

public class SimpleHttpConsumer {

    public static void main(String[] args) throws Exception {

        String brokerUrl = "http://localhost:8080";
        String consumerId = "consumer-1";
        String topic = "test-topic";
        int partition = 0;

        long offset = fetchOffset(brokerUrl, consumerId, topic, partition);

        while (true) {
            String response = poll(
                    brokerUrl,
                    topic,
                    partition,
                    offset
            );

            if (!response.contains("messages")) {
                continue;
            }

            System.out.println("Consumed: " + response);

            // very naive parsing (for now)
            int lastOffsetIdx = response.lastIndexOf("\"offset\":");
            if (lastOffsetIdx != -1) {
                int start = lastOffsetIdx + 9;
                int end = response.indexOf(",", start);
                long lastOffset = Long.parseLong(
                        response.substring(start, end)
                );

                offset = lastOffset + 1;
                commitOffset(brokerUrl, consumerId, topic, partition, offset);
            }

            Thread.sleep(1000);
        }
    }

    private static String poll(
            String brokerUrl,
            String topic,
            int partition,
            long offset
    ) throws Exception {

        URL url = new URL(
                brokerUrl +
                        "/topics/" + topic +
                        "/partitions/" + partition +
                        "/poll?offset=" + offset +
                        "&timeoutMs=5000"
        );

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        return new String(conn.getInputStream().readAllBytes());
    }

    private static long fetchOffset(
            String brokerUrl,
            String consumerId,
            String topic,
            int partition
    ) throws Exception {

        URL url = new URL(
                brokerUrl +
                        "/offsets/" + consumerId +
                        "/" + topic +
                        "/" + partition
        );

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        String response = new String(conn.getInputStream().readAllBytes());
        return Long.parseLong(
                response.replaceAll("\\D+", "")
        );
    }

    private static void commitOffset(
            String brokerUrl,
            String consumerId,
            String topic,
            int partition,
            long offset
    ) throws Exception {

        URL url = new URL(
                brokerUrl +
                        "/offsets/" + consumerId +
                        "/" + topic +
                        "/" + partition
        );

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);

        String body = "{\"offset\":" + offset + "}";
        conn.getOutputStream().write(body.getBytes());
        conn.getInputStream().close();
    }
}
