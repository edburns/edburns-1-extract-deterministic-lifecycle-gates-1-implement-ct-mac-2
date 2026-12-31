package org.eclipse.cargotracker.interfaces.booking.web;

import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;

import static org.junit.Assert.*;

public class ChangeArrivalDeadlineDateDialogViewTest {

    @Test
    public void viewDeclaresMetadataAndValidation() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        Document view = factory.newDocumentBuilder().parse(new File(
                "src/main/webapp/admin/dialogs/changeArrivalDeadlineDate.xhtml"));

        Element metadata = element(view, "http://xmlns.jcp.org/jsf/core", "metadata");
        Element head = element(view, "http://xmlns.jcp.org/jsf/html", "head");
        assertSame(view.getDocumentElement(), metadata.getParentNode());
        assertSame(view.getDocumentElement(), head.getParentNode());
        assertTrue((metadata.compareDocumentPosition(head) & org.w3c.dom.Node.DOCUMENT_POSITION_FOLLOWING) != 0);
        assertEquals("trackingId", element(view, "http://xmlns.jcp.org/jsf/core", "viewParam").getAttribute("name"));
        assertEquals("#{changeArrivalDeadlineDate.trackingId}",
                element(view, "http://xmlns.jcp.org/jsf/core", "viewParam").getAttribute("value"));
        assertEquals("#{changeArrivalDeadlineDate.load}",
                element(view, "http://xmlns.jcp.org/jsf/core", "viewAction").getAttribute("action"));

        Element picker = element(view, "http://primefaces.org/ui", "datePicker");
        assertEquals("#{changeArrivalDeadlineDate.arrivalDeadlineDate}", picker.getAttribute("value"));
        assertEquals("MM/dd/yyyy", picker.getAttribute("pattern"));
        assertEquals("true", picker.getAttribute("required"));
        assertEquals(picker.getAttribute("id"), element(view, "http://primefaces.org/ui", "focus").getAttribute("for"));
        assertEquals(picker.getAttribute("id"), element(view, "http://primefaces.org/ui", "message").getAttribute("for"));
        boolean associatedLabel = false;
        for (int i = 0; i < view.getElementsByTagNameNS("http://primefaces.org/ui", "outputLabel").getLength(); i++) {
            Element label = (Element) view.getElementsByTagNameNS("http://primefaces.org/ui", "outputLabel").item(i);
            associatedLabel |= picker.getAttribute("id").equals(label.getAttribute("for"));
        }
        assertTrue(associatedLabel);

        Element cancel = (Element) view.getElementsByTagNameNS("http://primefaces.org/ui", "commandButton").item(0);
        Element update = (Element) view.getElementsByTagNameNS("http://primefaces.org/ui", "commandButton").item(1);
        assertEquals("#{changeArrivalDeadlineDateDialog.cancel()}", cancel.getAttribute("action"));
        assertEquals("@this", cancel.getAttribute("process"));
        assertEquals("#{changeArrivalDeadlineDate.changeArrivalDeadline()}", update.getAttribute("action"));
        assertEquals("@form", update.getAttribute("update"));
        assertTrue(update.getAttribute("oncomplete").contains("removeAttribute('data-deadline-saving')"));
    }

    @Test
    public void notRoutedTableOpensDeadlineDialogAndRefreshesOnReturn() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        Document view = factory.newDocumentBuilder().parse(new File(
                "src/main/webapp/admin/tables/listNotRouted.xhtml"));

        Element link = null;
        Element action = null;
        for (int i = 0; i < view.getElementsByTagNameNS("http://primefaces.org/ui", "commandLink").getLength(); i++) {
            Element candidate = (Element) view.getElementsByTagNameNS("http://primefaces.org/ui", "commandLink").item(i);
            if ("arrivalDeadlineToUpdate".equals(candidate.getAttribute("id"))) {
                link = candidate;
            } else if ("deadlineDialogAction".equals(candidate.getAttribute("id"))) {
                action = candidate;
            }
        }
        assertNotNull(link);
        assertNotNull(action);
        assertSame(element(view, "http://primefaces.org/ui", "dataTable").getParentNode(), action.getParentNode());
        assertEquals("#{listCargo.openDeadlineDialog(param.deadlineTrackingId, changeArrivalDeadlineDateDialog)}",
                action.getAttribute("action"));
        assertEquals("#{cargoNotRouted.trackingId}",
                link.getAttributeNS("http://xmlns.jcp.org/jsf/passthrough", "data-deadline-tracking-id"));
        assertEquals("return requestCargoDeadline(this);", link.getAttribute("onclick"));
        assertEquals("Change arrival deadline for cargo #{cargoNotRouted.trackingId}: #{cargoNotRouted.arrivalDeadlineDate}",
                link.getAttribute("ariaLabel"));
        assertEquals("#{cargoNotRouted.arrivalDeadlineDate}",
                ((Element) link.getElementsByTagNameNS("http://xmlns.jcp.org/jsf/html", "outputText").item(0))
                        .getAttribute("value"));
        assertEquals("fa fa-edit", ((Element) link.getElementsByTagNameNS("http://www.w3.org/1999/xhtml", "i").item(0))
                .getAttribute("class"));
        Element ajax = (Element) action.getElementsByTagNameNS("http://primefaces.org/ui", "ajax").item(0);
        assertEquals("dialogReturn", ajax.getAttribute("event"));
        assertEquals("#{changeArrivalDeadlineDateDialog.handleReturn}", ajax.getAttribute("listener"));
        assertEquals("tableNotRouted", ajax.getAttribute("update"));
        Element tooltip = (Element) link.getElementsByTagNameNS("http://primefaces.org/ui", "tooltip").item(0);
        assertEquals("arrivalDeadlineToUpdate", tooltip.getAttribute("for"));
        assertEquals("Click to change cargo arrival deadline date.", tooltip.getAttribute("value"));
    }

    private static Element element(Document view, String namespace, String name) {
        return (Element) view.getElementsByTagNameNS(namespace, name).item(0);
    }
}
