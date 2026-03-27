package com.melot.kk.activity.camp.server.model.domain;

import cn.hutool.core.collection.CollectionUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author yanqing.zou
 * @date 2023-03-23 16:29
 * Description
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Page<T> implements Serializable {

    private static final long serialVersionUID = -7367507181129486012L;

    private Integer pageNum;

    private Integer pageSize;

    private Integer pageCount;

    private Integer count;

    private List<T> list;


    public Page(List<T> list, Integer pageNum, Integer pageSize){
        if(CollectionUtil.isEmpty(list)){
            this.pageNum = pageNum;
            this.pageSize = pageSize;
            this.pageCount = 0;
            this.count = 0;
            return ;
        }

        if(pageNum == 0) {
            pageNum = 1;
        }
        if(pageSize == null){
            pageSize = 10;
        }
        int pageCount = (int)Math.ceil((float)list.size()/(float)pageSize);
        int start = Math.min((pageNum -1) * pageSize, Math.max(pageCount-1,0) * pageSize);
        int end = Math.min(pageNum * pageSize, list.size());

        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.pageCount = pageCount;
        this.count = list.size();
        this.list = list.subList(start, end);
    }

    public Page(List<T> list){
        this.list = list;
    }

    public Page(Integer pageNum, Integer pageSize, List<T> list){
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.list = list;
    }


    public Page(Integer pageNum, Integer pageSize){
        this.pageNum = pageNum;
        this.pageSize = pageSize;
    }



}
