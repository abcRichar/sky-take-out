package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.entity.ShoppingCart;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.service.ShoppingCartService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class ShoppingCartServiceImpl implements ShoppingCartService {

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 添加购物车
     *
     */
    public void addShoppingCart(ShoppingCartDTO shoppingCartDTO) {
        // 判断当前添加购物车的商品是否已经存在
        ShoppingCart ShoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, ShoppingCart);
        Long userId = BaseContext.getCurrentId();
        ShoppingCart.setUserId(userId);
        List<ShoppingCart> list = shoppingCartMapper.list(ShoppingCart);

        // 存在数量加一
        if (list != null && list.size() > 0) {
            ShoppingCart cart = list.get(0);
            cart.setNumber(cart.getNumber() + 1);
            shoppingCartMapper.updateNumberById(cart);
        } else {
            // 不存在，添加到购物车
            // 判断本次添加到购物车的是菜品还是套餐
            Long dishId = shoppingCartDTO.getDishId();
            if (dishId != null) {
                // 本次添加到购物车的是菜品
                Dish dish = dishMapper.getById(dishId);
                ShoppingCart.setName(dish.getName());
                ShoppingCart.setImage(dish.getImage());
                ShoppingCart.setAmount(dish.getPrice());
            } else {
                // 本次添加到购物车是套餐
                Long setmealId = shoppingCartDTO.getSetmealId();
                Setmeal setmeal = setmealMapper.getById(setmealId);
                ShoppingCart.setName(setmeal.getName());
                ShoppingCart.setImage(setmeal.getImage());
                ShoppingCart.setAmount(setmeal.getPrice());
            }
            ShoppingCart.setNumber(1);
            ShoppingCart.setCreateTime(LocalDateTime.now());
            shoppingCartMapper.insert(ShoppingCart);
        }


    }

    /**
     * 查看购物车
     * @return
     * */
    public List<ShoppingCart> showShoppingCart() {
        // 获取当前用户
        Long userId = BaseContext.getCurrentId();
        ShoppingCart shoppingCart = ShoppingCart.builder()
                .userId(userId)
                .build();
        List<ShoppingCart> list = shoppingCartMapper.list(shoppingCart);
        return list;
    }

    /**
     *  清空购物车
     *  @return
     * */
    public void cleanShoppingCart() {
        Long userId = BaseContext.getCurrentId();
        shoppingCartMapper.deleteByUserId(userId);
    }
}
