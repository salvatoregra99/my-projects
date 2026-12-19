<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.example.model.Regione" %>
<%@ page import="com.example.model.Provincia" %>
<%@ page import="com.example.model.Comune" %>
<%@ page import="static com.example.controllers.ComuniJspController.*" %>
<%--
Comuni per regione e provincia, resa da ComuniJspController (/jcomuni).
Tre parti, ognuna mostrata solo quando ha i dati:
1. form della regione   (sempre)
2. form della provincia (se e' stata scelta una regione)
3. tabella dei comuni   (se e' stata scelta una provincia)
Ogni form fa GET su /jcomuni: la scelta arriva come parametro dell'URL.
Chiamata diretta (/jsp/comuni.jsp): attributi assenti, redirect al controller.
--%>
<%
    List<Regione> regioni = (List<Regione>) request.getAttribute(PARM_REGIONI_LIST);
    if (regioni == null) {
        /* nessun controller a monte: lo si chiama, e il browser mostra /jcomuni */
        response.sendRedirect(request.getContextPath() + "/jcomuni");
        return;     /* interrompe la JSP: niente HTML dopo il redirect */
    }
    List<Provincia> province = (List<Provincia>) request.getAttribute(PARM_PROVINCE_LIST);
    List<Comune> comuni = (List<Comune>) request.getAttribute(PARM_COMUNI_LIST);
    Integer idRegione = (Integer) request.getAttribute(PARM_ID_REGIONE);
    Integer idProvincia = (Integer) request.getAttribute(PARM_ID_PROVINCIA);
%>
<!DOCTYPE html>
<html lang="it">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <link rel="stylesheet" type="text/css" href="<%= request.getContextPath() %>/css/table.css">
        <title>Comuni</title>
    </head>
    <body>
        <h1>Comuni per regione e provincia</h1>

        <%-- 1. la regione: la scelta ricarica la pagina con ?idRegione=... --%>
        <form action="<%= request.getContextPath() %>/jcomuni" method="get">
            <label for="idRegione">Regione</label>
            <select id="idRegione" name="idRegione">
                <option value="">-- scegliere una regione --</option>
                <% for (Regione r : regioni) { %>
                <%-- selected sulla regione gia' scelta, per ritrovarla dopo il ricaricamento --%>
                <option value="<%= r.getId() %>" <%= r.getId().equals(idRegione) ? "selected" : "" %>><%= r.getNome() %></option>
                <% } %>
            </select>
            <button type="submit">Mostra le province</button>
        </form>

        <%-- 2. la provincia: solo dopo la regione --%>
        <% if (idRegione != null) { %>
        <form action="<%= request.getContextPath() %>/jcomuni" method="get">
            <%-- la regione scelta viaggia di nuovo con il secondo form, nascosta --%>
            <input type="hidden" name="idRegione" value="<%= idRegione %>">
            <label for="idProvincia">Provincia</label>
            <select id="idProvincia" name="idProvincia">
                <option value="">-- scegliere una provincia --</option>
                <% for (Provincia p : province) { %>
                <option value="<%= p.getId() %>" <%= p.getId().equals(idProvincia) ? "selected" : "" %>><%= p.getNome() %> (<%= p.getSiglaAutomobilistica() %>)</option>
                <% } %>
            </select>
            <button type="submit">Mostra i comuni</button>
        </form>
        <% } %>

        <%-- 3. i comuni: solo dopo la provincia --%>
        <% if (idProvincia != null) { %>
        <p>Numero di comuni trovati: <%= comuni.size() %></p>
        <table>
            <caption>Comuni della provincia</caption>
            <tr>
                <th>Id</th>
                <th>Comune</th>
                <th>Codice catastale</th>
                <th>Capoluogo</th>
                <th>Latitudine</th>
                <th>Longitudine</th>
            </tr>
            <%-- una riga della tabella per ogni comune della lista --%>
            <% for (Comune c : comuni) { %>
            <tr>
                <td><%= c.getId() %></td>
                <td><%= c.getNome() %></td>
                <td><%= c.getCodiceCatastale() %></td>
                <%-- 1 = capoluogo di provincia; 0 o NULL = no --%>
                <td><%= Integer.valueOf(1).equals(c.getCapoluogoProvincia()) ? "sì" : "" %></td>
                <td><%= c.getLatitudine() %></td>
                <td><%= c.getLongitudine() %></td>
            </tr>
            <% } %>
        </table>
        <% } %>

        <p><a href="<%= request.getContextPath() %>/">Torna alla pagina iniziale</a></p>
    </body>
</html>
