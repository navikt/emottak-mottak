Dette er en app som skal leve så lenge det mottas trekkmeldinger gjennom emottak, deretter kan den fjernes.
Målet er at alle som sender trekk gjennom emottak, går over til å bruke ekstern-trekk-api

Funksjonalitet:

#### Lytte på kafka-topic hvor emottak produserer trekkinnmeldinger (fellesformat-XML) til OS, for hver mottatt melding:
- sende melding uforandret til OS sin MQ-kø, slik ebms-send-in gjør idag
- mottatt melding kan committes etter at den er lagt på MQ-køen, for å gjøre “prod-løpet” mest mulig robust ?
- validere meldingen ihht. regler spesifisert av OS
- lagre/sende valideringsresultat ihht. spec TODO kan brukes til avstemming, eller det som blir bestemt for ny løsning
- avhengig av valideringsresultat: sende meldingen til Trekkregisteret, med valideringsresultat (mulig avviste meldinger ikke skal videre)
- når OS er sanert (feature-flagg): responsmelding med valideringsresultat sendes til Emottak sin MQ-kø for responser (logges i utsendingslogg?)

#### Lytte på NY MQ-kø for responser fra OS, for hver mottatt respons:
- lagre/sende OS-respons ihht. spec TODO kan brukes til avstemming
- responsmelding sendes til Emottak sin MQ-kø for responser

#### actions

Velger å ikke ta med digestabot, da vi foreløpig plukker docker image slik:
`FROM europe-north1-docker.pkg.dev/cgr-nav/pull-through/nav.no/jre:openjdk-25`
og da vil digestabot ikke kunne oppdatere til nyeste versjon.

### Avklaringer å gjøre:
- valideringslogikken som implementeres idag av OS (kan den være her, eller må den i Registret?)
- hva må gjøres med fellesformat-XML for å kunne sende den til Trekkregisteret?

### Gjenstående:
- MQ-lytter og isready-sjekk på MQ
- få emottak-topic, kanskje egen MQ-systembruker ?
- implementer respons-bygging
- implementer validering som OS
- respons til register
- når vi har overtatt api'et: rute responser til api/emottak
- 