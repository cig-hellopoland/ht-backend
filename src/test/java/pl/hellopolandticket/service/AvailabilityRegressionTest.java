package pl.hellopolandticket.service;
import java.lang.reflect.Field;
import java.util.Date;
import java.util.List;
import java.util.Set;
import pl.hellopolandticket.model.sightevent.SightEvent;
import pl.hellopolandticket.model.ticket.partner.TicketPool;
import pl.hellopolandticket.model.ticket.partner.TicketPoolDefinition;
import pl.hellopolandticket.model.util.AvailableTicketNumberAssociation;
import pl.hellopolandticket.service.AvailableTicketNumberAssociationService;
import pl.hellopolandticket.service.SightEventService;
import pl.hellopolandticket.service.TicketPoolDefinitionService;

public class AvailabilityRegressionTest {
  @org.junit.Test public void missingPoolDoesNotHideOtherOffers() throws ReflectiveOperationException {
    var empty = definition(1, false);
    var available = definition(2, false);
    var soldOut = definition(3, false);
    var recurring = definition(4, true);
    var availablePool = new TicketPool(available);
    available.setTicketPools(List.of(availablePool));
    soldOut.setTicketPools(List.of(new TicketPool(soldOut)));

    var service = new SightEventService();
    setField(service, "ticketPoolDefService", new TicketPoolDefinitionService() {
      @Override
      public List<TicketPoolDefinition> getAvailable(Set<Long> ids, Date from, Date to) {
        return List.of(empty, available, soldOut, recurring);
      }
    });
    setField(service, "atnaService", new AvailableTicketNumberAssociationService() {
      @Override
      public List<AvailableTicketNumberAssociation> getAvailabilityOfTicketsForNonCyclicTicketPool(
          TicketPool pool) {
        if (pool != availablePool) {
          return List.of();
        }
        var association = new AvailableTicketNumberAssociation();
        association.setTicketPool(pool);
        return List.of(association);
      }
    });

    Set<Long> actual = service.getAvailableSightEventsIds(Set.of(1L, 2L, 3L, 4L));
    if (!actual.equals(Set.of(2L, 4L))) {
      throw new AssertionError("Expected available offers 2 and 4, got " + actual);
    }
    System.out.println("PASS: empty and sold-out pools excluded; available and recurring offers preserved");
  }

  private static TicketPoolDefinition definition(long id, boolean recurring)
      throws ReflectiveOperationException {
    var event = new SightEvent();
    setField(event, "id", id);
    var definition = new TicketPoolDefinition();
    setField(definition, "id", id);
    definition.setSightEvent(event);
    definition.setIsCyclic(recurring);
    definition.setTicketPools(List.of());
    return definition;
  }

  private static void setField(Object target, String name, Object value)
      throws ReflectiveOperationException {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
