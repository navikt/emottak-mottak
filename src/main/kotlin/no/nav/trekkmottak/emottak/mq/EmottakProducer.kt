package no.nav.trekkmottak.emottak.mq

class EmottakProducer(val mqKonfigurasjon: MqKonfigurasjon) {

    val mqClient = MqClient(mqKonfigurasjon)

    suspend fun send(respons: String) {
        mqClient.sendMessage(mqKonfigurasjon.emottak_respons_queue, respons)
    }
}