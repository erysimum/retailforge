package com.amitshahi.retailforge.inventory.stock;

import jakarta.validation.constraints.Positive;

public record ReserveRequest(@Positive int quantity) {}
