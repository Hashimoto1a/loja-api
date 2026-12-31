package com.hashimoto1a.loja_api.services.order;

import com.hashimoto1a.loja_api.common.PageResponse;
import com.hashimoto1a.loja_api.dto.order.CreateOrderRequest;
import com.hashimoto1a.loja_api.dto.order.OrderResponse;
import com.hashimoto1a.loja_api.exceptions.catalog.ResourceNotFoundException;
import com.hashimoto1a.loja_api.model.Order;
import com.hashimoto1a.loja_api.model.OrderItem;
import com.hashimoto1a.loja_api.model.Product;
import com.hashimoto1a.loja_api.repository.OrderRepository;
import com.hashimoto1a.loja_api.repository.ProductRepository;
import com.hashimoto1a.loja_api.repository.UserRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orders;
    private final ProductRepository products;
    private final UserRepository users;

    public OrderService(OrderRepository orders, ProductRepository products, UserRepository users) {
        this.orders = orders;
        this.products = products;
        this.users = users;
    }

    @Transactional
    public OrderResponse create(UUID userId, CreateOrderRequest request){
        Map<Long, Integer> quantities = new LinkedHashMap<>();
        request.items().forEach(i -> quantities.merge(i.productId(), i.quantity(), Integer::sum));

        Order order = new Order(users.getReferenceById(userId));

        for(Map.Entry<Long, Integer> entry: quantities.entrySet()){
            Product product = products.findById(entry.getKey()).filter(Product::isActive).
                    orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found: " + entry.getKey()));
            product.decreaseStock(entry.getValue());
            order.addItem(new OrderItem(product, entry.getValue()));
        }
        return OrderResponse.from(orders.save(order));
    }

    public PageResponse<OrderResponse> findMine(UUID userId, Pageable pageable){
        return PageResponse.from(orders.findByUserId(userId, pageable).map(OrderResponse::from));
    }

    public OrderResponse findMine(UUID userId, UUID orderId){
        return OrderResponse.from(orders.findByIdAndUserId(userId, orderId).
                orElseThrow(() -> new ResourceNotFoundException("Order not found")));
    }

    @Transactional
    public OrderResponse cancel(UUID userId, UUID orderId) {
        Order order = orders.findByIdAndUserId(orderId, userId).
                orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        order.cancel();
        return OrderResponse.from(order);
    }

}