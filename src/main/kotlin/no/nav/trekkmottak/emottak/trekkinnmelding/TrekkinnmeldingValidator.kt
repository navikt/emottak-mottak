package no.nav.trekkmottak.emottak.trekkinnmelding

data class ValideringsResultat(val akseptert: Boolean) {
}

class TrekkinnmeldingValidator {
    fun valider(trekkInnmelding: String): ValideringsResultat {
        // todo implementer det samme som OS gjør
        // hvis man trenger oversikt over tidligere mottatte innmeldinger (for duplikatsjekk o.l)
        // må dette kanskje gjøres i selve Trekkregisteret ?
        return ValideringsResultat(true)
    }

}