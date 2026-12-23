package no.nav.trekkmottak.emottak.mq

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mu.KotlinLogging
import no.nav.trekkmottak.emottak.kafka.KafkaKonfigurasjon
import no.nav.trekkmottak.emottak.responsmelding.ResponsMottaker
import no.nav.trekkmottak.emottak.trekkinnmelding.TrekkinnmeldingMottaker
import org.apache.kafka.clients.consumer.Consumer
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.slf4j.MarkerFactory
import tools.jackson.databind.ObjectMapper
import java.time.Duration

private val logger = KotlinLogging.logger { }
private val team_logs = MarkerFactory.getMarker("TEAM_LOGS")

class ResponsMottak(val mqKonfigurasjon: MqKonfigurasjon, val responsMottaker: ResponsMottaker) {

    suspend fun start() {
        val queue = mqKonfigurasjon.os_respons_queue
        // todo create listener for queue
        // behandling av mottatte meldinger:
        val receivedRespons: String = "todo"
        responsMottaker.mottaRespons(receivedRespons)
    }

    fun stop() {
        // todo stop listener
    }
}