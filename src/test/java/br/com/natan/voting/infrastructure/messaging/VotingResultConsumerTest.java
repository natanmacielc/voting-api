package br.com.natan.voting.infrastructure.messaging;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VotingResultConsumerTest {
    private final VotingResultConsumer votingResultConsumer = new VotingResultConsumer();

    @Test
    void givenRecord__thenProcessResult() {
        final ConsumerRecord<String, String> consumerRecord = new ConsumerRecord<>("voting-topic", 0, 0, "test-key", "test-value");
        assertDoesNotThrow(() -> votingResultConsumer.onBatch(List.of(consumerRecord), null));
    }
}