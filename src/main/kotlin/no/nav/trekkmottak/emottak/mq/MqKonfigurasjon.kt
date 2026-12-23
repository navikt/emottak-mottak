package no.nav.trekkmottak.emottak.mq

import io.ktor.http.hostIsIp
import org.apache.kafka.clients.CommonClientConfigs
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.producer.ProducerConfig
import org.apache.kafka.common.config.SslConfigs
import org.apache.kafka.common.security.auth.SecurityProtocol
import org.apache.kafka.common.serialization.StringDeserializer
import java.util.Properties

class MqKonfigurasjon( // todo mulig vi trenger forskjellig konfig for de forskjellige køene
    val hostname: String,
    val port: Int,
    val queueManager: String,
    val channel: String,
    val os_innmelding_queue: String,
    val os_respons_queue: String,
    val emottak_respons_queue: String,
    val username: String,
    val password: String,
) {
    companion object {
        val default get() = MqKonfigurasjon(
            hostname = requireNotNull(System.getenv("MQ_HOST")) { "Expected MQ_HOST" },
            port = requireNotNull(System.getenv("MQ_PORT")) { "1413" }.toInt(),
            queueManager = requireNotNull(System.getenv("MQ_MANAGER")) { "Expected MQ_MANAGER" },
            channel = requireNotNull(System.getenv("MQ_CHANNEL")) { "Expected MQ_CHANNEL" },
            os_innmelding_queue = requireNotNull(System.getenv("MQ_OS_INN")) { "Expected MQ_OS_INN" },
            os_respons_queue = requireNotNull(System.getenv("MQ_OS_UT")) { "Expected MQ_OS_UT" },
            emottak_respons_queue = requireNotNull(System.getenv("MQ_EMOTTAK_UT")) { "Expected MQ_EMOTTAK_UT" },
            username = requireNotNull(System.getenv("MQ_USER")) { "Expected MQ_USER" },
            password = requireNotNull(System.getenv("MQ_PW")) { "Expected MQ_PW" }
        )
    }

    init {
        check(!hostname.contains("Expected")) { "Expected hostname to be set" }
    }

}