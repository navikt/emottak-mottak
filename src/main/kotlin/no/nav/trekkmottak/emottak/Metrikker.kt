package no.nav.trekkmottak.emottak

import io.micrometer.prometheusmetrics.PrometheusConfig
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry

object Metrikker {
    val register = PrometheusMeterRegistry(PrometheusConfig.DEFAULT)
}