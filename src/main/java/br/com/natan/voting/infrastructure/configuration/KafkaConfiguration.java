package br.com.natan.voting.infrastructure.configuration;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.kafka.listener.ContainerProperties.AckMode.MANUAL_IMMEDIATE;

/**
 * Configurações de infraestrutura para integração com Apache Kafka.
 * <p>
 * Expõe beans para:
 * <ul>
 *   <li>Criação/declaração do tópico de resultados ({@link #topic(String)}).</li>
 *   <li>Container factory de consumidores em <em>batch</em> com acknowledge manual imediato
 *       ({@link #kafkaBatchManualAckFactory(String, String)}).</li>
 * </ul>
 * </p>
 */
@Configuration
public class KafkaConfiguration {

    /**
     * Declara o tópico Kafka utilizado pela aplicação.
     *
     * @param topic nome do tópico, obtido de {@code spring.application.topic}.
     * @return bean {@link NewTopic} com 1 partição e fator de replicação 1.
     */
    @Bean
    public NewTopic topic(@Value("${spring.application.topic}") String topic) {
        return new NewTopic(topic, 1, (short)1);
    }

    /**
     * Factory de listeners Kafka configurada para consumo em lote e acknowledge manual.
     * <p>
     * Propriedades principais:
     * <ul>
     *   <li>{@code bootstrap.servers}: endereço do cluster Kafka.</li>
     *   <li>{@code group.id}: identificador do grupo de consumidores.</li>
     *   <li>{@code enable.auto.commit=false}: desativa commit automático de offsets.</li>
     *   <li>{@code AckMode.MANUAL_IMMEDIATE}: confirma offsets manualmente e imediatamente quando solicitado.</li>
     *   <li>{@code setBatchListener(true)}: entrega registros em lotes para o listener.</li>
     * </ul>
     * </p>
     *
     * @param bootstrapServers lista de brokers Kafka ({@code spring.kafka.bootstrap-servers}).
     * @param consumerGroupId  identificador do grupo de consumidores ({@code spring.kafka.consumer.group-id}).
     * @return {@link ConcurrentKafkaListenerContainerFactory} pronta para ser usada por {@code @KafkaListener}.
     */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, String> kafkaBatchManualAckFactory(
            @Value("${spring.kafka.bootstrap-servers}") String bootstrapServers,
            @Value("${spring.kafka.consumer.group-id}") String consumerGroupId
    ) {
        final Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, consumerGroupId);
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");

        final DefaultKafkaConsumerFactory<String, String> cf = new DefaultKafkaConsumerFactory<>(props);
        final ConcurrentKafkaListenerContainerFactory<String, String> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(cf);
        factory.setBatchListener(true);
        factory.getContainerProperties().setAckMode(MANUAL_IMMEDIATE);
        return factory;
    }
}
