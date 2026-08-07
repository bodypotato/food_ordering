package com.body.food_ordering.result;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.util.List;

@Data
public class PageResult<T> {
    private List<T> records;
    private Long total;
    private Long pages;
    private Long current;
    private Long size;

    private PageResult(IPage<T> page){
        this.records = page.getRecords();
        this.total = page.getTotal();
        this.pages = page.getPages();
        this.current = page.getCurrent();
        this.size = page.getSize();
    }

    public static<T> PageResult<T> success(IPage<T> page){
        return new PageResult<>(page);
    }
}
