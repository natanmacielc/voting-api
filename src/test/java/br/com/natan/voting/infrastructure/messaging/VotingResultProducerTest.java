package br.com.natan.voting.infrastructure.messaging;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.Message;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VotingResultProducerTest {
    @InjectMocks
    private VotingResultProducer votingResultProducer;
    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @Test
    void givenValue__thenPublishEvent() {
        when(kafkaTemplate.send(any(Message.class))).thenReturn(new CompletableFuture<>());
        assertDoesNotThrow(() -> votingResultProducer.send(""));
    }
}