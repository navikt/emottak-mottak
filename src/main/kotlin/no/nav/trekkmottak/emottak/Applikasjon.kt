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
import no.nav.trekkmottak.emottak.kafka.KafkaKonfigurasjon
import no.nav.trekkmottak.emottak.kafka.TrekkinnmeldingsMottak
import no.nav.trekkmottak.emottak.kafka.TrekkregisterProducer
import no.nav.trekkmottak.emottak.responsavstemming.ResponsRepository
import no.nav.trekkmottak.emottak.trekkinnmelding.TrekkinnmeldingMottaker
import no.nav.trekkmottak.emottak.trekkinnmelding.TrekkinnmeldingValidator
import org.apache.kafka.clients.admin.AdminClient
import java.util.concurrent.TimeUnit

val kafkaAdminklient = AdminClient.create(KafkaKonfigurasjon.default.adminConfig())
// todo feature flag, dette kan vi også vente med til det nærmer seg at OS forsvinner.....
// fint å legge opp til at prosessen støtter situasjonen når OS er borte
val osErSanert = false

private fun Application.module() {
    routing {
        internalNaisRoutes()
    }

    val responsRepository = ResponsRepository()
    val trekkinnmeldingValidator = TrekkinnmeldingValidator()
    val trekkregisterProducer = TrekkregisterProducer()
    val trekkinnmeldingMottaker = TrekkinnmeldingMottaker(trekkinnmeldingValidator, responsRepository, trekkregisterProducer)
    val innmeldingsMottak = TrekkinnmeldingsMottak(trekkinnmeldingMottaker)

    launch {
        innmeldingsMottak.start()
    }

    monitor.subscribe(ApplicationStopping) {
        innmeldingsMottak.stop()
    }
}

private fun Route.internalNaisRoutes() {
    route("internal") {
        get("/isAlive") {
            call.respondText("ALIVE")
        }
        get("/isReady") {
            val kafkaHealthy = true
            try {
                kafkaAdminklient.listTopics()
                    .namesToListings()
                    .get(3, TimeUnit.SECONDS) != null
            } catch (_: Exception) {
                false
            }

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