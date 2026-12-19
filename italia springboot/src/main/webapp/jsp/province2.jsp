<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.example.model.Provincia" %>
<%@ page import="com.example.model.Regione" %>
<%@ page import="static com.example.controllers.ProvinceJspController.*" %>
<%--
Elenco delle province con selezione per regione. La vista e' resa da
ProvinceJspController (/jprovince/regione), che mette nel request:
- la lista delle regioni (PARM_REGIONI_LIST), per la select
- la lista delle province gia' filtrata (PARM_PROVINCE_LIST), per la tabella
Il parametro scelto (?idRegione=5) si rilegge qui dalla request, per
rimettere "selected" sulla regione scelta.
Chiamata diretta (/jsp/province2.jsp): gli attributi mancano, si rimanda
al controller con un redirect (stesso schema di province.jsp).
Nota: commenti Java solo a blocco, come in province.jsp.
--%>
<%
    List<Provincia> province = (List<Provincia>) request.getAttribute(PARM_PROVINCE_LIST);
    List<Regione> regioni = (List<Regione>) request.getAttribute(PARM_REGIONI_LIST);
    if (province == null || regioni == null) {
        /* nessun controller a monte: lo si chiama, e il browser mostra /jprovince/regione */
        response.sendRedirect(request.getContextPath() + "/jprovince/regione");
        return;     /* interrompe la JSP: niente HTML dopo il redirect */
    }
    /* valore grezzo del parametro: null se manca, "" se scelta "Tutte le regioni" */
    String idRegioneSelezionata = request.getParameter(PARM_ID_REGIONE);
%>
<!DOCTYPE html>
<html lang="it">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <%-- percorso assoluto con il context path: regge qualunque URL della pagina --%>
        <link rel="stylesheet" type="text/css" href="<%= request.getContextPath() %>/css/table.css">
        <title>Province per regione</title>
    </head>
    <body>
        <h1>Elenco delle Province per Regione</h1>


        <form method="get" action="<%= request.getContextPath() %>/jprovince/regione">
            <label for="regione">Regione:</label>
            <%-- name = PARM_ID_REGIONE: lo stesso nome letto dal controller con @RequestParam --%>
            <select name="<%= PARM_ID_REGIONE %>" id="regione">
                <option value="" <%= (idRegioneSelezionata == null || idRegioneSelezionata.isEmpty()) ? "selected" : "" %>>Tutte le regioni</option>
                <%-- una opzione per ogni regione; "selected" su quella scelta --%>
                <% for (Regione regione : regioni) { %>
                <option value="<%= regione.getId() %>" <%= String.valueOf(regione.getId()).equals(idRegioneSelezionata) ? "selected" : "" %>><%= regione.getNome() %></option>
                <% } %>
            </select>
            <button type="submit">Filtra</button>
        </form>

        <p>Numero di province trovate: <%= province.size() %></p>

        <table>
            <caption>Elenco delle province</caption>
            <tr>
                <th>Id</th>
                <th>Provincia</th>
                <th>Sigla</th>
                <th>Id Regione</th>
                <th>Città metropolitana</th>
                <th>Latitudine</th>
                <th>Longitudine</th>
            </tr>
            <%-- una riga della tabella per ogni provincia della lista (gia' filtrata dal controller) --%>
            <% for (Provincia provincia : province) { %>
            <tr>
                <td><%= provincia.getId() %></td>
                <td><%= provincia.getNome() %></td>
                <td><%= provincia.getSiglaAutomobilistica() %></td>
                <td><%= provincia.getIdRegione() %></td>
                <%-- colonna che ammette NULL: cella vuota invece di "null" --%>
                <td><%= provincia.getCodiceCittaMetropolitana() == null ? "" : provincia.getCodiceCittaMetropolitana() %></td>
                <td><%= provincia.getLatitudine() %></td>
                <td><%= provincia.getLongitudine() %></td>
            </tr>
            <% } %>
        </table>
    </body>
</html>