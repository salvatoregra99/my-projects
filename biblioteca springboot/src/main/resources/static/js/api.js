/*
 * Funzioni comuni a tutte le pagine del client.
 * Ogni pagina include prima questo file, poi il proprio script.
 *
 * Il contratto con il server e' in CONTRATTO-API.md:
 *   - risposta corretta: un DTO in JSON;
 *   - risposta di errore: { "stato": 409, "messaggio": "..." }.
 */

/*
 * Chiama l'API e restituisce i dati della risposta, gia' convertiti in
 * oggetti JavaScript.
 *   metodo  'GET', 'POST', 'PUT', 'PATCH'
 *   url     relativo, es. 'api/utenti/7' (senza "/" iniziale: vale con
 *           qualunque context path)
 *   corpo   facoltativo: l'oggetto da inviare come JSON
 * Se il server risponde con un errore, lancia un Error con il messaggio
 * dell'ErroreDto: chi chiama lo raccoglie con try/catch.
 */
async function chiamaApi(metodo, url, corpo) {
    const opzioni = { method: metodo, headers: {} };

    if (corpo !== undefined) {
        opzioni.headers['Content-Type'] = 'application/json';
        opzioni.body = JSON.stringify(corpo);   // oggetto -> testo JSON
    }

    const response = await fetch(url, opzioni);

    // il corpo si legge come testo e poi si converte: cosi' una risposta
    // vuota o non JSON non blocca lo script
    const testo = await response.text();
    let dati = null;
    try {
        dati = JSON.parse(testo);
    } catch (e) {
        dati = null;
    }

    // fetch NON fallisce su 404, 409, ...: va controllato response.ok
    if (!response.ok) {
        if (dati !== null && dati.messaggio) {
            throw new Error(dati.messaggio);              // ErroreDto
        }
        throw new Error('Errore HTTP ' + response.status); // altri errori
    }
    return dati;
}

/*
 * Mostra un messaggio in un elemento della pagina.
 *   errore = true  -> stile rosso; false -> stile verde
 */
function mostraMessaggio(elemento, testo, errore) {
    elemento.textContent = testo;
    elemento.className = 'messaggio ' + (errore ? 'errore' : 'ok');
}

// toglie il messaggio
function nascondiMessaggio(elemento) {
    elemento.textContent = '';
    elemento.className = '';
}

/*
 * Aggiunge a una riga <tr> una cella <td> con del testo.
 * textContent inserisce testo puro: un "<" nei dati non diventa HTML.
 * null e undefined diventano una cella vuota.
 */
function aggiungiCella(riga, testo) {
    const cella = document.createElement('td');
    if (testo !== null && testo !== undefined) {
        cella.textContent = testo;
    }
    riga.appendChild(cella);
    return cella;
}

/*
 * Aggiunge a una riga una cella con un bottone.
 *   azione: la funzione da eseguire al click
 */
function aggiungiBottone(riga, etichetta, azione) {
    const cella = document.createElement('td');
    const bottone = document.createElement('button');
    bottone.textContent = etichetta;
    bottone.addEventListener('click', azione);
    cella.appendChild(bottone);
    riga.appendChild(cella);
    return bottone;
}

/*
 * Data del server ("2026-11-25") nel formato italiano ("25/11/2026").
 * null resta null (es. prestito non ancora restituito).
 */
function formattaData(data) {
    if (data === null || data === undefined) {
        return null;
    }
    const parti = data.split('-');              // [anno, mese, giorno]
    return parti[2] + '/' + parti[1] + '/' + parti[0];
}

/*
 * Testo che descrive una pagina di risultati (PaginaDto), es.
 * "Pagina 1 di 61 - 1214 righe". Le pagine del server partono da 0,
 * quelle mostrate all'utente da 1.
 */
function descriviPagina(pagina) {
    if (pagina.totaleRighe === 0) {
        return 'Nessun risultato';
    }
    return 'Pagina ' + (pagina.pagina + 1) + ' di ' + pagina.totalePagine
        + ' - ' + pagina.totaleRighe + ' righe';
}
