package com.melot.kk.activity.camp.api.domain;


import com.melot.kk.activity.base.util.client.domain.RewardDTO;

import java.io.Serializable;
import java.util.List;

/**
 * RewardHisDTO.
 *
 * @author junjian.lan@melot.cn
 * description:
 * path:com.melot.kk.activity.combat.server.domain-RewardHisDTO
 * date: 2023/2/16 9:44
 * version: 1.0.0
 */
public class RewardHisDTO implements Serializable {
    private static final long serialVersionUID = 441796639337154026L;
    
    private Long timestamp;
    
    private List<RewardDTO> hisInfo;
    
    @Override
    public String toString() {
        return "RewardHisDTO{" +
                "timestamp=" + timestamp +
                ", hisInfo=" + hisInfo +
                '}';
    }
    
    public Long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }
    
    public List<RewardDTO> getHisInfo() {
        return hisInfo;
    }
    
    public void setHisInfo(List<RewardDTO> hisInfo) {
        this.hisInfo = hisInfo;
    }
}
