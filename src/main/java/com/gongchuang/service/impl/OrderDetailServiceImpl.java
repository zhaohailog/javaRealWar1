package com.gongchuang.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gongchuang.dao.OrderDetailDao;
import com.gongchuang.domain.OrderDetail;
import com.gongchuang.service.OrderDetailService;
import org.springframework.stereotype.Service;

@Service
public class OrderDetailServiceImpl extends ServiceImpl<OrderDetailDao, OrderDetail>  implements OrderDetailService {
}
