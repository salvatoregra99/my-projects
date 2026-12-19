/*
 * Dettaglio di una pubblicazione, con i suoi esemplari.
 *   GET   api/pubblicazioni/{id}             dettaglio (3.2)
 *   POST  api/prestiti                       presta un esemplare (3.6)
 *   POST  api/pubblicazioni/{id}/esemplari   nuovo esemplare (3.9)
 *   PATCH api/esemplari/{id}                 cambio di conservazione (3.10)
 */

const STATI = ['BUONO', 'DANNEGGIATO', 'RITIRATO'];

// l'id arriva nell'indirizzo della pagina: pubblicazione.html?id=1
const idPubblicazione = new URLSearchParams(window.location.search).get('id');

const messaggio = document.getElementById('messaggio');
const corpoTabella = document.querySelector('#tabella tbody');
const campoIdUtente = document.getElementById('idUtente');
const formEsemplare = document.getElementById('formEsemplare');

formEsemplare.addEventListener('submit', function (evento) {
    evento.preventDefault();
    nuovoEsemplare();
});

// all'apertura della pagina si caricano i dati
carica();

async function carica() {
    if (idPubblicazione === null) {
        mostraMessaggio(messaggio, 'Manca l\'id della pubblicazione nell\'indirizzo', true);
        return;
    }
    try {
        const p = await chiamaApi('GET', 'api/pubblicazioni/' + idPubblicazione);
        mostraScheda(p);
        mostraEsemplari(p.esemplari);
    } catch (errore) {
        mostraMessaggio(messaggio, errore.message, true);
    }
}

function mostraScheda(p) {
    document.getElementById('titolo').textContent = p.titolo;
    document.getElementById('id').textContent = p.id;
    document.getElementById('opera').textContent = p.opera;
    document.getElementById('editore').textContent = p.editore;
    document.getElementById('anno').textContent = p.anno;
    document.getElementById('lingua').textContent = p.lingua;
    document.getElementById('pagine').textContent = p.pagine;
    // ?? : se l'ISBN e' null si mostra un trattino
    document.getElementById('isbn').textContent = p.isbn ?? '-';
}

function mostraEsemplari(esemplari) {
    corpoTabella.replaceChildren();

    for (const e of esemplari) {
        const riga = document.createElement('tr');
        aggiungiCella(riga, e.codiceInventario);
        aggiungiCella(riga, e.collocazione);
        aggiungiCella(riga, e.disponibile ? 'si' : 'no');

        // tendina con i tre stati, gia' posizionata su quello attuale
        const cellaStato = aggiungiCella(riga, null);
        const tendina = document.createElement('select');
        for (const stato of STATI) {
            const opzione = document.createElement('option');
            opzione.value = stato;
            opzione.textContent = stato;
            opzione.selected = stato === e.conservazione;
            tendina.appendChild(opzione);
        }
        cellaStato.appendChild(tendina);

        // la funzione del click "ricorda" e e tendina di questa riga
        aggiungiBottone(riga, 'Salva stato', function () {
            cambiaConservazione(e.id, tendina.value);
        });

        const bottonePresta = aggiungiBottone(riga, 'Presta', function () {
            presta(e.id);
        });
        bottonePresta.disabled = !e.disponibile;

        corpoTabella.appendChild(riga);
    }
}

async function presta(idEsemplare) {
    const idUtente = campoIdUtente.value;
    if (idUtente === '') {
        mostraMessaggio(messaggio, 'Indicare l\'id dell\'utente a cui prestare', true);
        return;
    }
    try {
        // Number(...): il campo contiene testo, il server vuole un numero
        const prestito = await chiamaApi('POST', 'api/prestiti', {
            idUtente: Number(idUtente),
            idEsemplare: idEsemplare
        });
        mostraMessaggio(messaggio, 'Prestito ' + prestito.id + ' aperto per ' + prestito.utente
            + ', da restituire entro il ' + formattaData(prestito.dataScadenza), false);
        carica();                                   // aggiorna "disponibile"
    } catch (errore) {
        mostraMessaggio(messaggio, errore.message, true);
    }
}

async function cambiaConservazione(idEsemplare, stato) {
    try {
        const e = await chiamaApi('PATCH', 'api/esemplari/' + idEsemplare, { conservazione: stato });
        mostraMessaggio(messaggio, 'Esemplare ' + e.codiceInventario + ' ora in stato ' + e.conservazione, false);
        carica();
    } catch (errore) {
        mostraMessaggio(messaggio, errore.message, true);
    }
}

async function nuovoEsemplare() {
    const collocazione = document.getElementById('collocazione').value.trim();
    // collocazione vuota -> null: e' facoltativa
    const corpo = { collocazione: collocazione === '' ? null : collocazione };
    try {
        const e = await chiamaApi('POST', 'api/pubblicazioni/' + idPubblicazione + '/esemplari', corpo);
        mostraMessaggio(messaggio, 'Registrato l\'esemplare ' + e.codiceInventario, false);
        formEsemplare.reset();                      // svuota il form
        carica();
    } catch (errore) {
        mostraMessaggio(messaggio, errore.message, true);
    }
}
