package com.example.api.mapper;

import com.example.api.model.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 仓库库存 MyBatis Mapper
 */
@Mapper
public interface InventoryMapper {

    Inventory findByWidAndCid(@Param("wid") String wid, @Param("cid") String cid);

    /**
     * 仓库无此商品则插入，已有则原子累加。
     * 依赖 inventory 表上的 (wid, cid) 唯一键，否则并发下仍会插入重复行。
     * 插入分支的 id 由调用方传入（原生 SQL 不走 Hibernate 主键生成器）。
     */
    int upsertIncrease(@Param("id") String id,
                       @Param("wid") String wid,
                       @Param("cid") String cid,
                       @Param("name") String name,
                       @Param("delta") int delta);

    /**
     * 条件原子扣减仓库库存：仅当当前数量 &gt;= delta 时才扣减。
     * 判断与扣减在同一条 SQL 内由数据库完成，并发下不会超卖、不会扣成负数。
     *
     * @return 受影响行数，0 表示该仓库无此商品或库存不足
     */
    int decrease(@Param("wid") String wid, @Param("cid") String cid, @Param("delta") int delta);

}
