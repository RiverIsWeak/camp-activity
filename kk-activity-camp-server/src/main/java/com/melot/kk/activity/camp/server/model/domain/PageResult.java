package com.melot.kk.activity.camp.server.model.domain;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author yanqing.zou
 * @date 2023-04-20 13:55
 * Description
 */
@Data
@NoArgsConstructor
public class PageResult<T> extends Page<T> implements Serializable {
    private static final long serialVersionUID = 8479037384210161901L;

    private T t;

    private Integer start;

    private Integer end;


    public PageResult(Integer count, Integer pageCount, T t){
        setCount(count);
        setPageCount(pageCount);
        this.t = t;
    }

}
