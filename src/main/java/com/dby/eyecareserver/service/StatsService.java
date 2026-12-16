package com.dby.eyecareserver.service;

import com.dby.eyecareserver.vo.StatsVO;

/**
 * 统计业务接口。
 */
public interface StatsService {

    /** 管理端平台总览 */
    StatsVO overview();

    /** 当前登录用户的个人统计 */
    StatsVO mine(Integer userId);
}
