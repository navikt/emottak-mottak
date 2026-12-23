package no.nav.trekkmottak.emottak.mq

class OppdragzProducer(val mqKonfigurasjon: MqKonfigurasjon) {

    val mqClient = MqClient(mqKonfigurasjon)

    suspend fun send(trekkinnmelding: String) {
        mqClient.sendMessage(mqKonfigurasjon.os_innmelding_queue, trekkinnmelding)
    }
}