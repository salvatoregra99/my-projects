/*
 * Pagina dei prestiti.
 *   POST api/prestiti                     apertura (3.6)
 *   GET  api/prestiti/scaduti             scaduti, a pagine (3.8)
 *   POST api/prestiti/{id}/restituzione   restituzione (3.7)
 */

const RIGHE_PER_PAGINA = 20;

const messaggio = document.getElementById('messaggio');
const formPrestito = document.getElementById('formPrestito');
const infoPagina = document.getElementById('infoPagina');
const bottonePrecedente = document.getElementById('precedente');
const bottoneSuccessiva = document.getElementById('successiva');
const corpoTabella = document.querySelector('#tabella tbody');

let paginaCorrente = 0;

formPrestito.addEventListener('submit', function (evento) {
    evento.preventDefault();
    apri();
});

bottonePrecedente.addEventListener('click', function () {
    caricaScaduti(paginaCorrente - 1);
});

bottoneSuccessiva.addEventListener('click', function () {
    caricaScaduti(paginaCorrente + 1);
});

// all'apertura della pagina: prima pagina dei prestiti scaduti
caricaScaduti(0);

async function apri() {
    const idUtente = document.getElementById('idUtente').value;
    const idEsemplare = document.getElementById('idEsemplare').value;

    // campo vuoto -> null: il server risponde 400 con il suo messaggio
    const corpo = {
        idUtente: idUtente === '' ? null : Number(idUtente),
        idEsemplare: idEsemplare === '' ? null : Number(idEsemplare)
    };

    try {
        const p = await chiamaApi('POST', 'api/prestiti', corpo);
        mostraMessaggio(messaggio, 'Prestito ' + p.id + ': ' + p.titolo + ' (' + p.codiceInventario
            + ') a ' + p.utente + ', da restituire entro il ' + formattaData(p.dataScadenza), false);
        formPrestito.reset();
    } catch (errore) {
        mostraMessaggio(messaggio, errore.message, true);
    }
}

async function caricaScaduti(numeroPagina) {
    try {
        const pagina = await chiamaApi('GET', 'api/prestiti/scaduti?page=' + numeroPagina
            + '&size=' + RIGHE_PER_PAGINA);
        paginaCorrente = pagina.pagina;

        corpoTabella.replaceChildren();
        for (const p of pagina.contenuto) {
            const riga = document.createElement('tr');
            aggiungiCella(riga, p.id);
            aggiungiCella(riga, p.utente + ' (' + p.idUtente + ')');
            aggiungiCella(riga, p.titolo);
            aggiungiCella(riga, p.codiceInventario);
            aggiungiCella(riga, formattaData(p.dataPrestito));
            aggiungiCella(riga, formattaData(p.dataScadenza));
            aggiungiBottone(riga, 'Restituisci', function () {
                restituisci(p.id);
            });
            corpoTabella.appendChild(riga);
        }

        infoPagina.textContent = descriviPagina(pagina);
        bottonePrecedente.disabled = pagina.pagina === 0;
        bottoneSuccessiva.disabled = pagina.pagina >= pagina.totalePagine - 1;
    } catch (errore) {
        mostraMessaggio(messaggio, errore.message, true);
    }
}

async function restituisci(idPrestito) {
    try {
        const p = await chiamaApi('POST', 'api/prestiti/' + idPrestito + '/restituzione');
        mostraMessaggio(messaggio, 'Restituito: ' + p.titolo + ' (' + p.codiceInventario
            + ') da ' + p.utente, false);
        caricaScaduti(paginaCorrente);          // la riga sparisce dall'elenco
    } catch (errore) {
        mostraMessaggio(messaggio, errore.message, true);
    }
}
