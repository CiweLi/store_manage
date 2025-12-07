package com.example.springboot.service;

import cn.hutool.core.date.DateUtil;
import com.example.springboot.common.OrderEnum;
import com.example.springboot.common.config.JwtTokenUtils;
import com.example.springboot.entity.Account;
import com.example.springboot.entity.Goods;
import com.example.springboot.entity.Order;
import com.example.springboot.mapper.GoodsMapper;
import com.example.springboot.mapper.OrderMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class OrderService {
    @Resource
    private OrderMapper orderMapper;
    @Resource
    private GoodsMapper goodsMapper;

    // 事务保证：库存更新和订单创建的原子性
    @Transactional
    public void add(Order order) {
        // 1. 查询商品信息
        Goods goods = goodsMapper.selectById(order.getGoodsId());
        if (goods == null) {
            throw new RuntimeException("商品不存在");
        }

        // 2. 校验库存
        int currentStock = goods.getNumber();
        int requestNum = order.getNumber();
        if (currentStock < requestNum) {
            throw new RuntimeException("库存不足，当前库存：" + currentStock);
        }

        // 3. 更新商品库存
        goods.setNumber(currentStock - requestNum);
        goodsMapper.update(goods);

        // 4. 设置订单默认状态（待管理员审核）和创建时间
        order.setState("pending"); // pending：待审核；后续可通过update接口改为"completed"或"rejected"
        order.setTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));

        // 5. 新增订单（仅关联申领人userId，无卖家信息）
        orderMapper.insert(order);
    }

    // 管理员更新订单状态（例如：完成订单）
    public void update(Order order) {
        orderMapper.update(order);
    }

    public List<Order> selectAll() {
        return orderMapper.selectAll(null);
    }


    public PageInfo<Order> selectPageByBuyer(Order order, Integer pageNum, Integer pageSize) {
        Account account = JwtTokenUtils.getCurrentUser();
        order.setUserId(account.getId());
        PageHelper.startPage(pageNum, pageSize);
        List<Order> orderList = orderMapper.selectAll(order);
        return PageInfo.of(orderList);
    }

    public PageInfo<Order> selectPage(Order order, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Order> orderList = orderMapper.selectAll(order);
        return PageInfo.of(orderList);
    }


    public void deleteById(Integer id) {
        orderMapper.deleteById(id);
    }

}