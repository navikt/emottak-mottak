package no.nav.trekkmottak.emottak.kafka

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mu.KotlinLogging
import no.nav.trekkmottak.emottak.trekkinnmelding.TrekkinnmeldingMottaker
import org.apache.kafka.clients.consumer.Consumer
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.slf4j.MarkerFactory
import tools.jackson.databind.ObjectMapper
import java.time.Duration

private val logger = KotlinLogging.logger { }
private val team_logs = MarkerFactory.getMarker("TEAM_LOGS")

private val GROUP_ID = "emottak-mottak"
private val EMOTTAK_TOPIC = "TODO-emottak-topic"

class TrekkinnmeldingsMottak(val trekkinnmeldingMottaker: TrekkinnmeldingMottaker) {
    private val consumer: Consumer<String, String> =
        KafkaConsumer(KafkaKonfigurasjon.default.consumerConfig(GROUP_ID))

    suspend fun start() {
        consumer.subscribe(listOf(EMOTTAK_TOPIC))
        withContext(Dispatchers.IO) {
            while (true) {
                consumer.poll(Duration.ofMillis(100)).forEach { record ->
                    logger.info(marker = team_logs) {
                        "Lest Trekkinnmelding fra Emottak: ${record.value()}"
                    }
                    trekkinnmeldingMottaker.mottaTrekkinnmelding(record.value())
                }
            }
        }
    }
    fun stop() {
        consumer.close()
    }
}