package no.nav.trekkmottak.emottak.responsavstemming

import no.nav.trekkmottak.emottak.trekkinnmelding.ValideringsResultat

class ResponsRepository {
    // todo kan inneholde responser mottatt fra OS, og responser generert av egen validator
    // målet er at egne responser stemmer med de fra OS, som verifikasjon på at validering er korrekt implementert

    suspend fun lagreGenerertRespons(trekkinnmelding: String,  valideringsResultat: ValideringsResultat) {
        // f.eks.
        // - lagre i DB-tabell e.l
        // - sjekk om det finnes en lagret respons fra OS for samme innmelding
        //   Hvis ja: sjekk om resultatene er like, logg/send alert dersom de ikke er det
    }
}