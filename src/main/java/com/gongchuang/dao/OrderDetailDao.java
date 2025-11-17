package com.gongchuang.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gongchuang.domain.OrderDetail;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderDetailDao extends BaseMapper<OrderDetail> {
}
