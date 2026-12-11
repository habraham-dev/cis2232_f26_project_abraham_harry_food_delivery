package info.hccis.squash.repositories;

import info.hccis.squash.jpa.entity.FoodDeliveryOrder;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for food delivery orders. Spring Data JPA automatically provides
 * the basic database methods (save, findAll, findById, deleteById, count) so
 * we do not have to write any SQL for the CRUD functionality.
 *
 * @author Harry Abraham
 * @since 20261123
 * Issue#6
 * @modified 20261210 Harry Abraham Issue#8 Added the find by method used by the
 * search on the list page.
 */
@Repository
public interface FoodDeliveryOrderRepository extends CrudRepository<FoodDeliveryOrder, Integer> {

    /**
     * Find the orders where the customer name contains the first value and the
     * restaurant name contains the second value. Spring Data JPA builds the
     * query from the name of this method. An empty value matches every order.
     * https://www.baeldung.com/spring-jpa-like-queries
     *
     * @param customerName all or part of the customer name
     * @param restaurantName all or part of the restaurant name
     * @return the orders found
     * @since 20261210
     * @author Harry Abraham
     */
    List<FoodDeliveryOrder> findByCustomerNameContainingAndRestaurantNameContaining(String customerName, String restaurantName);

}
