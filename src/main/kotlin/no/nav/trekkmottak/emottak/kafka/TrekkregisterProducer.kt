package no.nav.trekkmottak.emottak.kafka

import org.apache.kafka.clients.producer.KafkaProducer
import org.apache.kafka.clients.producer.ProducerRecord

private val TREKKREGISTER_TOPIC = "skatt-og-trekk.skatt-og-trekk"

class TrekkregisterProducer {

    private val producer = KafkaProducer<String, String>(KafkaKonfigurasjon.default.producerConfig())

    fun send(melding: String) {
        producer.send(ProducerRecord(TREKKREGISTER_TOPIC, melding)).get()
    }
}