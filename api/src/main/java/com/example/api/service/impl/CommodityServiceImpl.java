package com.example.api.service.impl;

import com.example.api.model.entity.Commodity;
import com.example.api.repository.CommodityRepository;
import com.example.api.repository.InventoryRepository;
import com.example.api.service.CommodityService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
public class CommodityServiceImpl implements CommodityService {

    @Resource
    private CommodityRepository commodityRepository;

    @Resource
    private InventoryRepository inventoryRepository;

    @Override
    public Commodity save(Commodity commodity) {
        commodity.setCreateAt(new Date());
        commodity.setUpdateAt(new Date());
        return commodityRepository.save(commodity);
    }

    @Override
    public void update(Commodity commodity) {
        commodityRepository.save(commodity);
    }

    @Override
    public void delete(String id) throws Exception {
        // 仍有库存的商品不允许删除，否则仓库库存里会残留指向已删商品的记录
        if (!inventoryRepository.findAllByCid(id).isEmpty()) {
            throw new Exception("该商品仍有库存记录，请先出库清零后再删除");
        }
        commodityRepository.deleteById(id);
    }

    @Override
    public Commodity findById(String id) {
        return commodityRepository.findById(id).orElse(null);
    }

    @Override
    public List<Commodity> findAll() {
        return commodityRepository.findAll();
    }

    @Override
    public List<Commodity> findAllByLikeName(String name) {
        return commodityRepository.findByNameLike("%" + name + "%");
    }

}
