package com.melot.kk.activity.camp.server.model.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yanqing.zou
 * @date 2023-04-20 11:03
 * Description
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageInfo {

    private Integer pageCount;

    private Integer start;

    private Integer end;
}
