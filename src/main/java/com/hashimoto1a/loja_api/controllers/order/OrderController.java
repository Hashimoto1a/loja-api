package com.hashimoto1a.loja_api.controllers.order;

import com.hashimoto1a.loja_api.common.PageResponse;
import com.hashimoto1a.loja_api.dto.order.CreateOrderRequest;
import com.hashimoto1a.loja_api.dto.order.OrderResponse;
import com.hashimoto1a.loja_api.services.order.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService services;

    public OrderController(OrderService services) {
        this.services = services;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateOrderRequest request){

        return services.create(userId(jwt), request);
    }

    @GetMapping
    public PageResponse<OrderResponse> list(
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 20, sort = "createdAt",
                    direction = Sort.Direction.DESC) Pageable pageable){
        return services.findMine(userId(jwt), pageable);
    }

    @GetMapping("/{id}")
    public OrderResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id){
        return services.findMine(userId(jwt), id);
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){
        return services.cancel(userId(jwt), id);
    }

    private UUID userId(Jwt jwt){
        String subject = jwt.getSubject();
        if (subject == null){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return UUID.fromString(subject);
    }
}
