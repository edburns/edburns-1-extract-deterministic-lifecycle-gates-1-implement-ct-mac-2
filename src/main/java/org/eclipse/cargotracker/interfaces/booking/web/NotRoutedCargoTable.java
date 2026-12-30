package org.eclipse.cargotracker.interfaces.booking.web;

import org.eclipse.cargotracker.interfaces.booking.facade.dto.CargoRoute;
import org.primefaces.PrimeFaces;

import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class NotRoutedCargoTable implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private ListCargo listCargo;

    private List<CargoRoute> renderedCargos;

    public List<CargoRoute> getRenderedCargos() {
        return renderedCargos;
    }

    public void refresh() {
        // Keep the rendered rows stable through postback so a row index cannot change cargo.
        renderedCargos = listCargo.getNotRoutedCargos();
    }

    public void openDeadlineDialog(String trackingId, ChangeArrivalDeadlineDateDialog dialog) {
        for (CargoRoute cargo : listCargo.getNotRoutedCargos()) {
            if (cargo.getTrackingId().equals(trackingId)) {
                dialog.showDialog(trackingId);
                return;
            }
        }
        PrimeFaces.current().ajax().update("mainDash:tableNotRouted");
    }
}
