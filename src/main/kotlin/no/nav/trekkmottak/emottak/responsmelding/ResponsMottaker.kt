package no.nav.trekkmottak.emottak.responsmelding

import mu.KotlinLogging
import no.nav.trekkmottak.emottak.mq.EmottakProducer
import no.nav.trekkmottak.emottak.mq.MqKonfigurasjon
import org.slf4j.MarkerFactory

private val logger = KotlinLogging.logger { }
private val team_logs = MarkerFactory.getMarker("TEAM_LOGS")

class ResponsMottaker(val responsRepository: ResponsRepository,
                              val mqKonfigurasjon: MqKonfigurasjon
) {

    val emottakProducer = EmottakProducer(mqKonfigurasjon)

    suspend fun mottaRespons(respons: String) {
        logger.info("Behandler respons mottatt fra OS")
        // Mottatte meldinger kommer fra OS, og er fellesformat-XML

        responsRepository.lagreResponsFraOppdragZ(respons)

        // todo når ekstern-trekk-api er flyttet:
        // sjekk om responsen skal til emottak eller til api'et
        // Til emottak: som under
        // Til api: send til api'et sin topic istedenfor
        emottakProducer.send(respons)
        logger.info("Respons mottatt fra OS er ferdig behandlet")
    }
}