package com.example.api.model.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

/**
 * 库存（商品在各仓库的数量）
 * <p>
 * (wid, cid) 唯一约束是入库「原子累加」的前提：
 * InventoryMapper.upsertIncrease 依赖该唯一键触发 ON DUPLICATE KEY UPDATE，
 * 否则每次入库都会插入新行，导致出库时 selectOne 查出多条记录。
 */
@Data
@Entity
@Table(name = "inventory",
        uniqueConstraints = @UniqueConstraint(name = "uk_inventory_wid_cid",
                columnNames = {"wid", "cid"}))
@NoArgsConstructor
public class Inventory {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "org.hibernate.id.UUIDGenerator")
    private String id;

    //仓库id
    private String wid;

    //商品信息id
    private String cid;

    //商品名
    private String name;

    //所在位置区域
    private String location;

    //数量
    private Integer count;

}
