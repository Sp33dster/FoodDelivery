package pl.speedster.training.food.manager;

import pl.speedster.training.food.domain.Cart;
import pl.speedster.training.food.domain.Customer;
import pl.speedster.training.food.domain.Food;
import pl.speedster.training.food.domain.OrderItem;
import pl.speedster.training.food.service.LowBalanceException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

@Service
public class CartManager {

    private static final BigDecimal ZERO_MONEY = new BigDecimal("0.00");

    public void updateCart(Customer customer, Food food, int pieces) throws LowBalanceException {
        validateNonNegative(pieces);

        Cart cart = ensureCart(customer);
        ensureMutableItemsList(cart);

        Optional<OrderItem> existing = findItemInCart(cart, food);

        BigDecimal currentCartTotal = nz(cart.getPrice());
        BigDecimal currentItemTotal = existing.map(OrderItem::getPrice).orElse(ZERO_MONEY);
        BigDecimal newItemTotal = calculateItemTotal(food, pieces);

        BigDecimal newCartTotal = currentCartTotal.subtract(currentItemTotal).add(newItemTotal);

        validateBalance(customer, newCartTotal);

        if (pieces == 0) {
            removeItem(cart, existing);
        } else {
            updateOrAddItem(cart, food, pieces, newItemTotal, existing);
        }

        recalculateCartTotal(cart);
    }

    private void validateNonNegative(int pieces) {
        if (pieces < 0) {
            throw new IllegalArgumentException("Piece count must be non-negative.");
        }
    }

    private Cart ensureCart(Customer customer) {
        if (customer.getCart() == null) {
            customer.setCart(new Cart());
        }
        if (customer.getCart().getPrice() == null) {
            customer.getCart().setPrice(ZERO_MONEY);
        }
        return customer.getCart();
    }

    private void ensureMutableItemsList(Cart cart) {
        if (cart.getOrderItems() == null) {
            cart.setOrderItems(new ArrayList<>());
        } else if (!(cart.getOrderItems() instanceof ArrayList)) {
            cart.setOrderItems(new ArrayList<>(cart.getOrderItems()));
        }
    }

    private Optional<OrderItem> findItemInCart(Cart cart, Food food) {
        return cart.getOrderItems().stream()
                .filter(item -> sameFood(item.getFood(), food))
                .findFirst();
    }

    private boolean sameFood(Food a, Food b) {
        if (a == null || b == null) return false;
        if (a.getId() != null && b.getId() != null) {
            return a.getId().equals(b.getId());
        }
        return a.equals(b);
    }

    private BigDecimal calculateItemTotal(Food food, int pieces) {
        if (pieces == 0) return ZERO_MONEY;

        return nz(food.getPrice()).multiply(BigDecimal.valueOf(pieces));
    }

    private BigDecimal nz(BigDecimal v) {
        return v == null ? ZERO_MONEY : v;
    }

    private void validateBalance(Customer customer, BigDecimal newTotal) throws LowBalanceException {
        BigDecimal balance = nz(customer.getBalance());
        if (newTotal.compareTo(balance) > 0) {
            throw new LowBalanceException("Balance too low for updated cart.");
        }
    }

    private void removeItem(Cart cart, Optional<OrderItem> existing) {
        if (existing.isPresent()) {
            cart.getOrderItems().remove(existing.get());
        } else {
            throw new IllegalArgumentException("Cannot remove item not in cart.");
        }
    }

    private void updateOrAddItem(Cart cart, Food food, int pieces, BigDecimal newItemTotal, Optional<OrderItem> existing) {
        if (existing.isPresent()) {
            OrderItem item = existing.get();
            item.setPieces(pieces);
            item.setPrice(newItemTotal);
        } else {
            cart.getOrderItems().add(new OrderItem(food, pieces, newItemTotal));
        }
    }

    private void recalculateCartTotal(Cart cart) {

        BigDecimal total = cart.getOrderItems().stream()
                .map(oi -> nz(oi.getPrice()))
                .reduce(ZERO_MONEY, BigDecimal::add);
        cart.setPrice(total);
    }
}