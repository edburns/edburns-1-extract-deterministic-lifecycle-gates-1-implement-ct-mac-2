package org.eclipse.cargotracker.interfaces.booking.web;

import org.eclipse.cargotracker.interfaces.booking.facade.BookingServiceFacade;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.CargoRoute;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.Location;
import org.eclipse.cargotracker.interfaces.booking.facade.dto.RouteCandidate;
import org.junit.Test;

import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

public class ChangeArrivalDeadlineDateTest {

    @Test
    public void loadUsesTrackingIdAndDisplayedDate() throws Exception {
        FacadeSpy facade = new FacadeSpy();
        Date original = new SimpleDateFormat("MM/dd/yyyy HH:mm").parse("03/15/2014 18:45");
        facade.cargo = new CargoRoute("ABC123", "origin", "destination", original,
                false, false, "location", "status");
        ChangeArrivalDeadlineDate editor = editor(facade);
        editor.setTrackingId("ABC123");

        editor.load();

        assertEquals("ABC123", facade.loadedId);
        assertSame(facade.cargo, editor.getCargo());
        assertTrue(facade.cargo.getArrivalDeadline().length() > "03/15/2014".length());
        assertEquals("03/15/2014", new SimpleDateFormat("MM/dd/yyyy")
                .format(editor.getArrivalDeadlineDate()));
    }

    @Test
    public void loadAcceptsLocalizedDecimalDigits() throws Exception {
        FacadeSpy facade = new FacadeSpy();
        facade.cargo = cargo("\u0660\u0663/\u0661\u0665/\u0662\u0660\u0661\u0664");
        ChangeArrivalDeadlineDate editor = editor(facade);

        editor.load();

        assertEquals(new SimpleDateFormat("MM/dd/yyyy").parse("03/15/2014"),
                editor.getArrivalDeadlineDate());
    }

    @Test
    public void loadRejectsMalformedDatesAndClearsPreviousState() throws Exception {
        FacadeSpy facade = new FacadeSpy();
        ChangeArrivalDeadlineDate editor = editor(facade);
        String[] invalidDates = { "02/30/2024", "03/15/2014junk", "3/15/2014", null };
        for (String invalidDate : invalidDates) {
            facade.cargo = cargo("03/15/2014");
            editor.load();
            facade.cargo = cargo(invalidDate);
            try {
                editor.load();
                fail("Expected invalid date to be rejected: " + invalidDate);
            } catch (IllegalStateException expected) {
                assertTrue(expected.getMessage().contains("Invalid cargo arrival deadline date"));
            }
            assertNull(editor.getCargo());
            assertNull(editor.getArrivalDeadlineDate());
        }
    }

    @Test
    public void submitDelegatesSelectedDateAndPropagatesFacadeFailure() throws Exception {
        FacadeSpy facade = new FacadeSpy();
        ChangeArrivalDeadlineDate editor = editor(facade);
        Date selected = new Date(0);
        editor.setTrackingId("ABC123");
        editor.setArrivalDeadlineDate(selected);

        try {
            editor.changeArrivalDeadline();
            fail("Expected facade failure");
        } catch (IllegalStateException expected) {
            assertSame(facade.failure, expected);
        }
        assertEquals(1, facade.changeCalls);
        assertEquals("ABC123", facade.changedId);
        assertSame(selected, facade.changedDate);
    }

    @Test
    public void submitRejectsNullWithoutDelegating() throws Exception {
        FacadeSpy facade = new FacadeSpy();
        ChangeArrivalDeadlineDate editor = editor(facade);

        try {
            editor.changeArrivalDeadline();
            fail("Expected a required-date error");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("required"));
        }
        assertEquals(0, facade.changeCalls);
    }

    private static ChangeArrivalDeadlineDate editor(FacadeSpy facade) throws Exception {
        ChangeArrivalDeadlineDate editor = new ChangeArrivalDeadlineDate();
        Field field = ChangeArrivalDeadlineDate.class.getDeclaredField("bookingServiceFacade");
        field.setAccessible(true);
        field.set(editor, facade);
        return editor;
    }

    private static CargoRoute cargo(final String date) {
        return new CargoRoute("ABC123", "origin", "destination", new Date(),
                false, false, "location", "status") {
            @Override
            public String getArrivalDeadlineDate() {
                return date;
            }
        };
    }

    private static class FacadeSpy implements BookingServiceFacade {
        private CargoRoute cargo;
        private String loadedId;
        private String changedId;
        private Date changedDate;
        private int changeCalls;
        private final IllegalStateException failure = new IllegalStateException("facade failure");

        @Override
        public CargoRoute loadCargoForRouting(String trackingId) {
            loadedId = trackingId;
            return cargo;
        }

        @Override
        public boolean isUnroutedCargo(String trackingId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void changeDeadline(String trackingId, Date arrivalDeadline) {
            changeCalls++;
            changedId = trackingId;
            changedDate = arrivalDeadline;
            throw failure;
        }

        @Override
        public String bookNewCargo(String origin, String destination, Date arrivalDeadline) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void assignCargoToRoute(String trackingId, RouteCandidate route) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void changeDestination(String trackingId, String destinationUnLocode) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<RouteCandidate> requestPossibleRoutesForCargo(String trackingId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<Location> listShippingLocations() {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<CargoRoute> listAllCargos() {
            throw new UnsupportedOperationException();
        }
    }
}
