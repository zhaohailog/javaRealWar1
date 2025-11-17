package com.gongchuang.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gongchuang.dao.ShoppingCartDao;
import com.gongchuang.domain.ShoppingCart;
import com.gongchuang.service.ShoppingCartService;
import org.springframework.stereotype.Service;

@Service
public class ShopingCartServiceImpl extends ServiceImpl<ShoppingCartDao, ShoppingCart> implements ShoppingCartService {
}
