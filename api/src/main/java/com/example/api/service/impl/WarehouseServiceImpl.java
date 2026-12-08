package com.example.api.service.impl;

import com.example.api.model.entity.Warehouse;
import com.example.api.repository.WareHouseRepository;
import com.example.api.service.WarehouseService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
public class WarehouseServiceImpl implements WarehouseService {

    @Resource
    private WareHouseRepository wareHouseRepository;

    @Override
    public Warehouse save(Warehouse warehouse) throws Exception {
        String name = warehouse.getName() == null ? "" : warehouse.getName().trim();
        if (name.isEmpty()) {
            throw new Exception("仓库名称不能为空");
        }
        // 名称是业务标识，重复登记会让库存归属说不清，因此不允许重名
        Warehouse exist = wareHouseRepository.findByName(name);
        if (exist != null && !exist.getId().equals(warehouse.getId())) {
            throw new Exception("仓库名称已存在");
        }
        warehouse.setName(name);
        warehouse.setCreateAt(new Date());
        return wareHouseRepository.save(warehouse);
    }

    @Override
    public List<Warehouse> findAll() {
        return wareHouseRepository.findAll();
    }

    @Override
    public void delete(String id) {
        wareHouseRepository.deleteById(id);
    }

}
