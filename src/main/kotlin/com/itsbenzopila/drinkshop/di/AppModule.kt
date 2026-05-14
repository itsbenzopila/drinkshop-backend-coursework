package com.itsbenzopila.drinkshop.di

import com.itsbenzopila.drinkshop.data.repository.CartRepositoryImpl
import com.itsbenzopila.drinkshop.data.repository.CategoryRepositoryImpl
import com.itsbenzopila.drinkshop.data.repository.DrinkRepositoryImpl
import com.itsbenzopila.drinkshop.data.repository.OrderRepositoryImpl
import com.itsbenzopila.drinkshop.data.repository.UserRepositoryImpl
import com.itsbenzopila.drinkshop.domain.repository.CartRepository
import com.itsbenzopila.drinkshop.domain.repository.CategoryRepository
import com.itsbenzopila.drinkshop.domain.repository.DrinkRepository
import com.itsbenzopila.drinkshop.domain.repository.OrderRepository
import com.itsbenzopila.drinkshop.domain.repository.UserRepository
import com.itsbenzopila.drinkshop.domain.usecase.AddToCartUseCase
import com.itsbenzopila.drinkshop.domain.usecase.GetCartUseCase
import com.itsbenzopila.drinkshop.domain.usecase.GetCategoriesUseCase
import com.itsbenzopila.drinkshop.domain.usecase.GetDrinkByIdUseCase
import com.itsbenzopila.drinkshop.domain.usecase.GetDrinksUseCase
import com.itsbenzopila.drinkshop.domain.usecase.GetMeUseCase
import com.itsbenzopila.drinkshop.domain.usecase.GetOrderUseCase
import com.itsbenzopila.drinkshop.domain.usecase.GetOrdersUseCase
import com.itsbenzopila.drinkshop.domain.usecase.PlaceOrderUseCase
import com.itsbenzopila.drinkshop.domain.usecase.RemoveCartItemUseCase
import com.itsbenzopila.drinkshop.domain.usecase.SyncUserUseCase
import com.itsbenzopila.drinkshop.domain.usecase.UpdateCartItemUseCase
import com.itsbenzopila.drinkshop.domain.usecase.UpdateProfileUseCase
import com.itsbenzopila.drinkshop.services.LoyaltyService

/**
 * Ручной DI-контейнер (Service Locator) — собирает граф зависимостей при старте.
 */
class AppContainer {
    // Сервисы
    val loyaltyService: LoyaltyService = LoyaltyService()

    // Репозитории (data → domain interfaces)
    val userRepository: UserRepository = UserRepositoryImpl()
    val categoryRepository: CategoryRepository = CategoryRepositoryImpl()
    val drinkRepository: DrinkRepository = DrinkRepositoryImpl()
    val cartRepository: CartRepository = CartRepositoryImpl()
    val orderRepository: OrderRepository = OrderRepositoryImpl()

    // Use cases
    val syncUserUseCase = SyncUserUseCase(userRepository)
    val getMeUseCase = GetMeUseCase(userRepository)
    val updateProfileUseCase = UpdateProfileUseCase(userRepository)

    val getCategoriesUseCase = GetCategoriesUseCase(categoryRepository)
    val getDrinksUseCase = GetDrinksUseCase(drinkRepository)
    val getDrinkByIdUseCase = GetDrinkByIdUseCase(drinkRepository)

    val getCartUseCase = GetCartUseCase(cartRepository)
    val addToCartUseCase = AddToCartUseCase(cartRepository, drinkRepository)
    val updateCartItemUseCase = UpdateCartItemUseCase(cartRepository)
    val removeCartItemUseCase = RemoveCartItemUseCase(cartRepository)

    val placeOrderUseCase = PlaceOrderUseCase(cartRepository, orderRepository, userRepository, loyaltyService)
    val getOrdersUseCase = GetOrdersUseCase(orderRepository)
    val getOrderUseCase = GetOrderUseCase(orderRepository)
}
