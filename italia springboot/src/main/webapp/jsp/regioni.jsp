<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.example.model.Regione" %>
<%@ page import="static com.example.controllers.RegioniJspController.*" %>
<%--
Elenco delle regioni. La vista e' resa da RegioniJspController (/jregioni),
che mette la lista nell'attributo PARM_REGIONI_LIST e fa forward qui.
Chiamata diretta (/jsp/regioni.jsp): l'attributo manca, si rimanda al
controller con un redirect.
Nota: commenti Java solo a blocco, che reggono l'unione delle righe
fatta da un formatter; un commento // la' renderebbe codice il resto.
--%>
<%
    List<Regione> regioni = (List<Regione>) request.getAttribute(PARM_REGIONI_LIST);
    if (regioni == null) {
        /* nessun controller a monte: lo si chiama, e il browser mostra /jregioni */
        response.sendRedirect(request.getContextPath() + "/jregioni");
        return;     /* interrompe la JSP: niente HTML dopo il redirect */
    }
%>
<!DOCTYPE html>
<html lang="it">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <%-- percorso assoluto con il context path: regge qualunque URL della pagina --%>
        <link rel="stylesheet" type="text/css" href="<%= request.getContextPath() %>/css/table.css">
        <title>Regioni</title>
    </head>
    <body>
        <h1>Elenco delle Regioni</h1>
        <p>Numero di regioni trovate: <%= regioni.size() %></p>

        <table>
            <caption>Elenco delle regioni</caption>
            <tr>
                <th>Id</th>
                <th>Regione</th>
                <th>Latitudine</th>
                <th>Longitudine</th>
            </tr>
            <%-- una riga della tabella per ogni regione della lista --%>
            <% for (Regione regione : regioni) { %>
            <tr>
                <td><%= regione.getId() %></td>
                <td><%= regione.getNome() %></td>
                <td><%= regione.getLatitudine() %></td>
                <td><%= regione.getLongitudine() %></td>
            </tr>
            <% } %>
        </table>
    </body>
</html>
