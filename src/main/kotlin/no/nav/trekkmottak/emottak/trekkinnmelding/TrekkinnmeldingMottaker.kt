package no.nav.trekkmottak.emottak.trekkinnmelding

import mu.KotlinLogging
import no.nav.trekkmottak.emottak.kafka.TrekkregisterProducer
import no.nav.trekkmottak.emottak.osErSanert
import no.nav.trekkmottak.emottak.responsavstemming.ResponsRepository
import org.slf4j.MarkerFactory

private val logger = KotlinLogging.logger { }
private val team_logs = MarkerFactory.getMarker("TEAM_LOGS")

class TrekkinnmeldingMottaker(val trekkinnmeldingValidator: TrekkinnmeldingValidator,
                                val responsRepository: ResponsRepository,
                                val trekkregisterProducer: TrekkregisterProducer) {

    suspend fun mottaTrekkinnmelding(trekkInnmelding: String) {
        logger.info("Behandler Trekkinnmelding mottatt fra Emottak")
        // Mottatte meldinger kommer fra Emottak, og er fellesformat-XML

        sendTilOppdragZ(trekkInnmelding)
        logger.info("Trekkinnmelding sendt til OS")

        val valideringsResultat = trekkinnmeldingValidator.valider(trekkInnmelding)
        logger.info("Trekkinnmelding validert: $valideringsResultat")

        responsRepository.lagreGenerertRespons(trekkInnmelding, valideringsResultat)
        sendTilTrekkregister(trekkInnmelding, valideringsResultat)

        // skal ikke sende ut egen-genererte responser før OS er sanert. Inntil da brukes OS sine responser
        if (osErSanert) sendResponsTilEmottak(trekkInnmelding, valideringsResultat)
        logger.info("Trekkinnmelding mottatt fra Emottak er ferdig behandlet")
    }

    private fun sendTilOppdragZ(trekkInnmelding: String) {
        // todo MQ producer, putt på kø
    }

    private fun sendTilTrekkregister(trekkInnmelding: String, valideringsResultat: ValideringsResultat) {
        if (valideringsResultat.akseptert) {
            logger.info("Trekkinnmelding akseptert, videresender til Trekkregister")
            // todo mulig vi ikke kan sende fellesformat-xml direkte som dette ?
            trekkregisterProducer.send(trekkInnmelding)
        } else {
            logger.info("Trekkinnmelding ikke akseptert, sender IKKE til Trekkregister")
        }
    }

    private fun sendResponsTilEmottak(trekkInnmelding: String, valideringsResultat: ValideringsResultat) {
        if (valideringsResultat.akseptert) {
            logger.info("Trekkinnmelding akseptert, sender kvittering til Emottak")
            // todo MQ producer, bygg respons fra trekkmelding og resultat, putt på kø
        } else {
            logger.info("Trekkinnmelding IKKE akseptert, sender avvisning til Emottak")
            // todo MQ producer, bygg respons fra trekkmelding og resultat, putt på kø
        }
    }
}