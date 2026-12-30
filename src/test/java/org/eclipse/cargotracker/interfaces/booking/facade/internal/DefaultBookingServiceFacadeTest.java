package org.eclipse.cargotracker.interfaces.booking.facade.internal;

import org.eclipse.cargotracker.application.BookingService;
import org.eclipse.cargotracker.domain.model.cargo.Itinerary;
import org.eclipse.cargotracker.domain.model.cargo.TrackingId;
import org.eclipse.cargotracker.domain.model.location.UnLocode;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

public class DefaultBookingServiceFacadeTest {

    @Test
    public void testChangeDeadlineDelegatesToBookingService() throws Exception {
        BookingServiceSpy bookingService = new BookingServiceSpy();
        // Repositories are left unset, so any repository work would fail.
        DefaultBookingServiceFacade facade = new DefaultBookingServiceFacade();
        Field field = DefaultBookingServiceFacade.class
                .getDeclaredField("bookingService");
        field.setAccessible(true);
        field.set(facade, bookingService);
        Date arrivalDeadline = new Date();

        facade.changeDeadline("ABC123", arrivalDeadline);

        assertEquals(1, bookingService.calls);
        assertEquals(new TrackingId("ABC123"), bookingService.trackingId);
        assertSame(arrivalDeadline, bookingService.deadline);
    }

    private static class BookingServiceSpy implements BookingService {

        private int calls;
        private TrackingId trackingId;
        private Date deadline;

        @Override
        public void changeDeadline(TrackingId trackingId, Date deadline) {
            calls++;
            this.trackingId = trackingId;
            this.deadline = deadline;
        }

        @Override
        public TrackingId bookNewCargo(UnLocode origin, UnLocode destination,
                                       Date arrivalDeadline) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<Itinerary> requestPossibleRoutesForCargo(TrackingId trackingId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void assignCargoToRoute(Itinerary itinerary, TrackingId trackingId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void changeDestination(TrackingId trackingId, UnLocode unLocode) {
            throw new UnsupportedOperationException();
        }
    }
}
