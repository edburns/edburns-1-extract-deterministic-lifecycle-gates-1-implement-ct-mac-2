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
        assertFalse(update.hasAttribute("oncomplete"));
    }

    private static Element element(Document view, String namespace, String name) {
        return (Element) view.getElementsByTagNameNS(namespace, name).item(0);
    }
}
