package no.nav.trekkmottak.emottak.trekkinnmelding

import mu.KotlinLogging
import no.nav.trekkmottak.emottak.kafka.TrekkregisterProducer
import no.nav.trekkmottak.emottak.mq.EmottakProducer
import no.nav.trekkmottak.emottak.mq.MqKonfigurasjon
import no.nav.trekkmottak.emottak.mq.OppdragzProducer
import no.nav.trekkmottak.emottak.osErSanert
import no.nav.trekkmottak.emottak.responsmelding.EmottakResponsBygger
import no.nav.trekkmottak.emottak.responsmelding.ResponsRepository
import org.slf4j.MarkerFactory

private val logger = KotlinLogging.logger { }
private val team_logs = MarkerFactory.getMarker("TEAM_LOGS")

class TrekkinnmeldingMottaker(val responsRepository: ResponsRepository,
                                val mqKonfigurasjon: MqKonfigurasjon
) {
    val trekkinnmeldingValidator = TrekkinnmeldingValidator()
    val trekkregisterProducer = TrekkregisterProducer()
    val oppdragzProducer = OppdragzProducer(mqKonfigurasjon)
    val emottakProducer = EmottakProducer(mqKonfigurasjon)
    val emottakResponsBygger = EmottakResponsBygger()

    suspend fun mottaTrekkinnmelding(trekkInnmelding: String) {
        logger.info("Behandler Trekkinnmelding mottatt fra Emottak")
        // Mottatte meldinger kommer fra Emottak, og er fellesformat-XML

        oppdragzProducer.send(trekkInnmelding)
        logger.info("Trekkinnmelding sendt til OS")

        val valideringsResultat = trekkinnmeldingValidator.valider(trekkInnmelding)
        logger.info("Trekkinnmelding validert: $valideringsResultat")

        responsRepository.lagreGenerertRespons(trekkInnmelding, valideringsResultat)
        sendTilTrekkregister(trekkInnmelding, valideringsResultat)

        // skal ikke sende ut egen-genererte responser før OS er sanert. Inntil da brukes OS sine responser
        if (osErSanert) sendResponsTilEmottak(trekkInnmelding, valideringsResultat)
        logger.info("Trekkinnmelding mottatt fra Emottak er ferdig behandlet")
    }

    private suspend fun sendTilTrekkregister(trekkInnmelding: String, valideringsResultat: ValideringsResultat) {
        if (valideringsResultat.akseptert) {
            logger.info("Trekkinnmelding akseptert, videresender til Trekkregister")
            // todo mulig vi ikke kan sende fellesformat-xml direkte som dette ?
            trekkregisterProducer.send(trekkInnmelding)
        } else {
            logger.info("Trekkinnmelding ikke akseptert, sender IKKE til Trekkregister")
        }
    }

    private suspend fun sendResponsTilEmottak(trekkInnmelding: String, valideringsResultat: ValideringsResultat) {
        val respons = emottakResponsBygger.byggRespons(trekkInnmelding, valideringsResultat)
        if (valideringsResultat.akseptert) {
            logger.info("Trekkinnmelding akseptert, sender kvittering til Emottak")
        } else {
            logger.info("Trekkinnmelding IKKE akseptert, sender avvisning til Emottak")
        }
        emottakProducer.send(respons)
    }
}