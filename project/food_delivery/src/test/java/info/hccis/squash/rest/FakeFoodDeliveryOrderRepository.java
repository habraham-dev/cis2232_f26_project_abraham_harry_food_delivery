package info.hccis.squash.rest;

import info.hccis.squash.jpa.entity.FoodDeliveryOrder;
import info.hccis.squash.repositories.FoodDeliveryOrderRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A pretend database for the unit tests. It keeps orders in a list in memory
 * instead of MySQL, so the REST service can be tested without a database.
 *
 * It has the same methods as the real repository (save, findById, findAll,
 * deleteById, ...).
 *
 * @author Harry Abraham
 * @since 20261207
 * Issue#7
 * @modified 20261211 Harry Abraham Issue#8 Added the find by method that was
 * added to the real repository for the search on the list page.
 */
public class FakeFoodDeliveryOrderRepository implements FoodDeliveryOrderRepository {

    private final ArrayList<FoodDeliveryOrder> orders = new ArrayList<>();
    private int nextId = 1;

    public <S extends FoodDeliveryOrder> S save(S order) {
        if (order.getOrderId() == null) {
            order.setOrderId(nextId);
            nextId++;
        } else {
            deleteById(order.getOrderId());
        }
        orders.add(order);
        return order;
    }

    public <S extends FoodDeliveryOrder> Iterable<S> saveAll(Iterable<S> entities) {
        ArrayList<S> saved = new ArrayList<>();
        for (S entity : entities) {
            saved.add(save(entity));
        }
        return saved;
    }

    public Optional<FoodDeliveryOrder> findById(Integer id) {
        for (FoodDeliveryOrder order : orders) {
            if (order.getOrderId().equals(id)) {
                return Optional.of(order);
            }
        }
        return Optional.empty();
    }

    public boolean existsById(Integer id) {
        return findById(id).isPresent();
    }

    public Iterable<FoodDeliveryOrder> findAll() {
        return new ArrayList<>(orders);
    }

    public Iterable<FoodDeliveryOrder> findAllById(Iterable<Integer> ids) {
        ArrayList<FoodDeliveryOrder> found = new ArrayList<>();
        for (Integer id : ids) {
            Optional<FoodDeliveryOrder> order = findById(id);
            if (order.isPresent()) {
                found.add(order.get());
            }
        }
        return found;
    }

    public long count() {
        return orders.size();
    }

    public void deleteById(Integer id) {
        orders.removeIf(order -> order.getOrderId().equals(id));
    }

    public void delete(FoodDeliveryOrder entity) {
        deleteById(entity.getOrderId());
    }

    public void deleteAllById(Iterable<? extends Integer> ids) {
        for (Integer id : ids) {
            deleteById(id);
        }
    }

    public void deleteAll(Iterable<? extends FoodDeliveryOrder> entities) {
        for (FoodDeliveryOrder entity : entities) {
            deleteById(entity.getOrderId());
        }
    }

    public void deleteAll() {
        orders.clear();
    }

    public List<FoodDeliveryOrder> findByCustomerNameContainingAndRestaurantNameContaining(String customerName, String restaurantName) {
        ArrayList<FoodDeliveryOrder> found = new ArrayList<>();
        for (FoodDeliveryOrder order : orders) {
            if (order.getCustomerName().contains(customerName)
                    && order.getRestaurantName().contains(restaurantName)) {
                found.add(order);
            }
        }
        return found;
    }
}
