package no.nav.trekkmottak.emottak

import io.ktor.server.application.Application
import io.ktor.server.cio.CIO
import io.ktor.server.application.ApplicationStopping
import io.ktor.server.engine.embeddedServer
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.coroutines.launch
//import no.nav.skatteopplysninger.kafka.KafkaKonfigurasjon
//import no.nav.skatteopplysninger.kafka.KafkaMeldingsmottak
import org.apache.kafka.clients.admin.AdminClient
import java.util.concurrent.TimeUnit

//val kafkaAdminklient = AdminClient.create(KafkaKonfigurasjon.default.adminConfig())

private fun Application.module() {
    routing {
        internalNaisRoutes()
    }

//    val meldingsmottak = KafkaMeldingsmottak()
//    launch {
//        meldingsmottak.start()
//    }

//    monitor.subscribe(ApplicationStopping) {
//        meldingsmottak.stop()
//    }
}

private fun Route.internalNaisRoutes() {
    route("internal") {
        get("/isAlive") {
            call.respondText("ALIVE")
        }
        get("/isReady") {
            val kafkaHealthy = true
//            try {
//                kafkaAdminklient.listTopics()
//                    .namesToListings()
//                    .get(3, TimeUnit.SECONDS) != null
//            } catch (_: Exception) {
//                false
//            }

            if (kafkaHealthy) {
                call.respondText("ALIVE")
            } else {
                call.respond(
                    io.ktor.http.HttpStatusCode.ServiceUnavailable,
                    mapOf("status" to "DOWN", "kafka" to "unreachable")
                )
            }
        }
        get("/metrics") {
            call.respondText(Metrikker.register.scrape())
        }
    }
}

fun main() {
    embeddedServer(factory = CIO, port = 8080, module = Application::module).start(wait = true)
}