package com.gymtracker.common;

import java.util.List;

public class PageResult<T> {

    private List<T> records;
    private long total;
    private long page;
    private long size;

    public PageResult(List<T> records, long total, long page, long size) {
        this.records = records;
        this.total = total;
        this.page = page;
        this.size = size;
    }

    public List<T> getRecords() { return records; }
    public long getTotal() { return total; }
    public long getPage() { return page; }
    public long getSize() { return size; }

    public void setRecords(List<T> records) { this.records = records; }
    public void setTotal(long total) { this.total = total; }
    public void setPage(long page) { this.page = page; }
    public void setSize(long size) { this.size = size; }
}
