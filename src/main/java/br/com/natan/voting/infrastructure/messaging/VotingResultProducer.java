package br.com.natan.voting.infrastructure.messaging;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

/**
 * Produtor Kafka responsável por publicar resultados de votação.
 * <p>
 * Constrói mensagens {@link Message} com o payload de texto e um header indicando
 * o tópico de destino, delegando o envio ao {@link KafkaTemplate}.
 * O tópico é injetado via propriedade {@code spring.application.topic}.
 * </p>
 */
@Component
public class VotingResultProducer {
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topic;

    /**
     * Cria o produtor com o {@link KafkaTemplate} e o tópico configurado.
     *
     * @param kafkaTemplate template Kafka para publicar mensagens
     * @param topic         nome do tópico alvo ({@code spring.application.topic})
     */
    public VotingResultProducer(KafkaTemplate<String, String> kafkaTemplate, @Value("${spring.application.topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    /**
     * Publica uma mensagem no tópico configurado.
     * <p>
     * O payload será o {@code value} informado e o header {@code kafka_topic} é
     * adicionado ao {@link Message} para rastreabilidade.
     * </p>
     *
     * @param value conteúdo textual a ser enviado para o Kafka
     */
    public void send(String value) {
        final Message<String> msg = MessageBuilder.withPayload(value).setHeader("kafka_topic", topic).build();
        kafkaTemplate.send(msg);
    }
}
