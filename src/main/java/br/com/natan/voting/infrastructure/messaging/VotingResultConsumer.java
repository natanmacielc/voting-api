package br.com.natan.voting.infrastructure.messaging;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Consumidor Kafka responsável por processar resultados de votação em lote.
 * <p>
 * O listener lê mensagens do tópico configurado em {@code spring.application.topic}
 * utilizando o container factory {@code kafkaBatchManualAckFactory}, permitindo o
 * controle manual do acknowledge quando necessário.
 * </p>
 * <p>
 * As mensagens recebidas são registradas em log para posterior observabilidade
 * ou processamento assíncrono em outros componentes.
 * </p>
 */
@Component
@Slf4j
public class VotingResultConsumer {

    /**
     * Manipula um lote de registros provenientes do Kafka.
     *
     * @param records lista de {@link ConsumerRecord} recebidos no mesmo poll, mantendo a ordem por partição.
     * @param ack     objeto de acknowledge fornecido pelo Spring Kafka quando o modo de confirmação
     *                manual está habilitado; pode ser utilizado para confirmar o processamento do lote.
     */
    @KafkaListener(topics = "${spring.application.topic}", containerFactory = "kafkaBatchManualAckFactory")
    public void onBatch(List<ConsumerRecord<String,String>> records, Acknowledgment ack) {
        records.forEach(record -> log.info("{}", record.value()));
    }
}
